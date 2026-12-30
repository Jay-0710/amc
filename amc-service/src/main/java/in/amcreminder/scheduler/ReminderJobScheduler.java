package in.amcreminder.scheduler;

import in.amcreminder.enums.ContractStatus;
import in.amcreminder.enums.NotificationProvider;
import in.amcreminder.enums.NotificationStatus;
import in.amcreminder.enums.ReminderChannel;
import in.amcreminder.enums.ReminderJobStatus;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.AmcContract;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.NotificationLog;
import in.amcreminder.model.entity.ReminderJob;
import in.amcreminder.repository.AmcContractDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.NotificationLogDao;
import in.amcreminder.repository.ReminderJobDao;
import in.amcreminder.service.EmailService;
import in.amcreminder.service.WhatsAppClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReminderJobScheduler {

    private static final int BATCH_SIZE = 50;
    private static final int MAX_ATTEMPTS = 3;
    private static final int LOCK_MINUTES = 5;

    private final ReminderJobDao reminderJobDao;
    private final AmcContractDao amcContractDao;
    private final CustomerDao customerDao;
    private final NotificationLogDao notificationLogDao;
    private final WhatsAppClientService whatsAppClientService;
    private final EmailService emailService;

    @Scheduled(cron = "${scheduler.reminder.cron:0 */5 * * * *}")
    public void processDueReminders() {
        Date now = new Date();
        log.info("[ReminderScheduler] Running reminder dispatcher at {}", now);

        // 1. Recover abandoned jobs stuck in PROCESSING past lockedUntil
        recoverAbandonedJobs(now);

        // 2. Fetch and atomically process due jobs
        List<ReminderJob> dueJobs = reminderJobDao.findDueJobs(now, BATCH_SIZE);
        if (dueJobs.isEmpty()) {
            log.info("[ReminderScheduler] No due jobs found.");
            return;
        }

        log.info("[ReminderScheduler] Found {} candidate jobs to claim", dueJobs.size());

        for (ReminderJob candidate : dueJobs) {
            Date lockUntil = Date.from(Instant.now().plus(LOCK_MINUTES, ChronoUnit.MINUTES));

            // Atomically claim the job
            ReminderJob claimedJob = reminderJobDao.claimJob(candidate.get_id(), now, lockUntil);
            if (claimedJob == null) {
                // Another instance claimed this job
                log.debug("[ReminderScheduler] Job {} already claimed by another node.", candidate.get_id());
                continue;
            }

            processSingleJob(claimedJob);
        }

        log.info("[ReminderScheduler] Completed dispatch cycle at {}", new Date());
    }

    private void recoverAbandonedJobs(Date now) {
        try {
            long recovered = reminderJobDao.recoverAbandonedJobs(now);
            if (recovered > 0) {
                log.warn("[ReminderScheduler] Recovered {} abandoned jobs stuck in PROCESSING.", recovered);
            }
        } catch (Exception e) {
            log.error("[ReminderScheduler] Error recovering abandoned jobs: {}", e.getMessage(), e);
        }
    }

    public void processSingleJob(ReminderJob job) {
        String companyId = job.getCompanyId();
        UserInfo systemInfo = new UserInfo("scheduler", "scheduler", "ReminderScheduler");

        try {
            // 3. Validate AMC Contract
            AmcContract amc = amcContractDao.findByIdForCompany(job.getAmcContractId(), companyId);
            if (amc == null || amc.getStatus() != ContractStatus.ACTIVE || !amc.isReminderEnabled()) {
                log.info("[ReminderScheduler] Contract {} is inactive or cancelled. Skipping job {}",
                        job.getAmcContractId(), job.get_id());
                job.setStatus(ReminderJobStatus.SKIPPED);
                job.setLastError("Contract inactive or cancelled");
                reminderJobDao.update(job, systemInfo);
                return;
            }

            // 4. Validate Customer
            Customer customer = customerDao.findByIdForCompany(job.getCustomerId(), companyId);
            if (customer == null) {
                log.warn("[ReminderScheduler] Customer {} not found. Marking job {} as SKIPPED",
                        job.getCustomerId(), job.get_id());
                job.setStatus(ReminderJobStatus.SKIPPED);
                job.setLastError("Customer not found");
                reminderJobDao.update(job, systemInfo);
                return;
            }

            // 5. Validate Communication Consent
            if (customer.getWhatsAppConsent() != null && !customer.getWhatsAppConsent().isConsented()) {
                log.info("[ReminderScheduler] Customer {} opted out of communications. Skipping job {}",
                        customer.get_id(), job.get_id());
                job.setStatus(ReminderJobStatus.SKIPPED);
                job.setLastError("Customer opted out");
                reminderJobDao.update(job, systemInfo);
                return;
            }

            // 6. Dispatch message
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
            String expiryDateStr = sdf.format(amc.getEndDate());
            String amountStr = "INR " + amc.getAmount();

            String providerMessageId = null;
            NotificationProvider provider = NotificationProvider.META_WHATSAPP;
            String recipient = customer.getPhone();

            if (job.getChannel() == ReminderChannel.EMAIL || (job.getChannel() == ReminderChannel.BOTH && customer.getEmail() != null)) {
                provider = NotificationProvider.AWS_SES;
                recipient = customer.getEmail() != null ? customer.getEmail() : customer.getPhone();
                String subject = "Renewal Notice: AMC Contract " + amc.getAmcNumber();
                String body = String.format("<p>Dear %s,</p><p>Your AMC contract <b>%s</b> is due for renewal on <b>%s</b>. Amount: <b>%s</b>.</p><p>Please contact us to renew.</p>",
                        customer.getName(), amc.getAmcNumber(), expiryDateStr, amountStr);
                providerMessageId = emailService.sendMessage(List.of(recipient), subject, body);
            } else {
                providerMessageId = whatsAppClientService.sendTemplateReminder(
                        customer.getPhone(),
                        "amc_renewal_reminder_v1",
                        customer.getName(),
                        amc.getAmcNumber(),
                        expiryDateStr,
                        amountStr
                );
            }

            // 7. Record Notification Log
            NotificationLog logEntry = NotificationLog.builder()
                    .companyId(companyId)
                    .reminderJobId(job.get_id())
                    .customerId(customer.get_id())
                    .recipient(recipient)
                    .channel(job.getChannel())
                    .provider(provider)
                    .providerMessageId(providerMessageId)
                    .templateCode("amc_renewal_reminder_v1")
                    .status(NotificationStatus.SUBMITTED)
                    .sentAt(new Date())
                    .build();

            notificationLogDao.insert(logEntry, systemInfo);

            // 8. Update Job State to SUBMITTED
            job.setStatus(ReminderJobStatus.SUBMITTED);
            job.setProviderMessageId(providerMessageId);
            job.setLockedUntil(null);
            job.setLastError(null);
            reminderJobDao.update(job, systemInfo);

            log.info("[ReminderScheduler] Successfully dispatched reminder {} for AMC {}. ProviderMsgId: {}",
                    job.get_id(), amc.getAmcNumber(), providerMessageId);

        } catch (Exception e) {
            log.error("[ReminderScheduler] Error processing job {}: {}", job.get_id(), e.getMessage(), e);

            int currentAttempts = job.getAttemptCount() + 1;
            job.setAttemptCount(currentAttempts);
            job.setLastError(e.getMessage());

            if (currentAttempts >= MAX_ATTEMPTS) {
                job.setStatus(ReminderJobStatus.FAILED);
                job.setLockedUntil(null);
                log.error("[ReminderScheduler] Job {} exceeded max attempts ({}), marked FAILED", job.get_id(), MAX_ATTEMPTS);
            } else {
                // Exponential backoff: 5m, 15m, 45m
                long backoffMinutes = (long) Math.pow(3, currentAttempts) * 5L;
                job.setStatus(ReminderJobStatus.PENDING);
                job.setNextRetryAt(Date.from(Instant.now().plus(backoffMinutes, ChronoUnit.MINUTES)));
                job.setScheduledAt(job.getNextRetryAt());
                job.setLockedUntil(null);
                log.warn("[ReminderScheduler] Job {} failed attempt {}. Retrying in {} minutes",
                        job.get_id(), currentAttempts, backoffMinutes);
            }

            reminderJobDao.update(job, systemInfo);
        }
    }
}
