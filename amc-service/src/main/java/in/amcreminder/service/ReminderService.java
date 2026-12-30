package in.amcreminder.service;

import in.amcreminder.enums.ContractStatus;
import in.amcreminder.enums.NotificationProvider;
import in.amcreminder.enums.NotificationStatus;
import in.amcreminder.enums.ReminderChannel;
import in.amcreminder.enums.ReminderJobStatus;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.AmcContract;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.NotificationLog;
import in.amcreminder.model.entity.ReminderConfig;
import in.amcreminder.model.entity.ReminderJob;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.ManualReminderRequest;
import in.amcreminder.model.request.PaginationQueryParams;
import in.amcreminder.model.request.UpdateReminderConfigRequest;
import in.amcreminder.model.response.NotificationLogDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.model.response.ReminderConfigDto;
import in.amcreminder.model.response.ReminderJobDto;
import in.amcreminder.repository.AmcContractDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.NotificationLogDao;
import in.amcreminder.repository.ReminderConfigDao;
import in.amcreminder.repository.ReminderJobDao;
import in.amcreminder.util.PaginatedResponseUtil;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderService {

    private final ReminderConfigDao reminderConfigDao;
    private final ReminderJobDao reminderJobDao;
    private final NotificationLogDao notificationLogDao;
    private final CustomerDao customerDao;
    private final AmcContractDao amcContractDao;
    private final IAmcRequestContextFacade contextFacade;
    private final WhatsAppClientService whatsAppClientService;
    private final EmailService emailService;

    public ReminderConfigDto getReminderConfig() {
        String companyId = contextFacade.getCompanyId();
        ReminderConfig config = getOrCreateDefaultConfig(companyId);
        return mapToConfigDto(config);
    }

    public ReminderConfigDto updateReminderConfig(UpdateReminderConfigRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        ReminderConfig config = getOrCreateDefaultConfig(companyId);
        if (request.getEnabled() != null) config.setEnabled(request.getEnabled());
        if (request.getChannel() != null) config.setChannel(request.getChannel());
        if (request.getOffsetDays() != null && !request.getOffsetDays().isEmpty()) config.setOffsetDays(request.getOffsetDays());
        if (request.getSendTime() != null) config.setSendTime(request.getSendTime());
        if (request.getTemplateCode() != null) config.setTemplateCode(request.getTemplateCode());
        if (request.getTimezone() != null) config.setTimezone(request.getTimezone());

        config = reminderConfigDao.update(config, userInfo);
        return mapToConfigDto(config);
    }

    public void generateReminderJobsForAmc(AmcContract amc) {
        if (!amc.isReminderEnabled() || amc.getStatus() != ContractStatus.ACTIVE) {
            log.info("Skipping reminder job generation for contract {}: status={}, reminderEnabled={}",
                    amc.get_id(), amc.getStatus(), amc.isReminderEnabled());
            return;
        }

        String companyId = amc.getCompanyId();
        ReminderConfig config = getOrCreateDefaultConfig(companyId);
        if (!config.isEnabled()) {
            log.info("Reminders disabled globally for company: {}", companyId);
            return;
        }

        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        ZoneId zoneId;
        try {
            zoneId = ZoneId.of(config.getTimezone());
        } catch (Exception e) {
            zoneId = ZoneId.of("Asia/Kolkata");
        }

        LocalTime sendTime = LocalTime.of(9, 0);
        try {
            sendTime = LocalTime.parse(config.getSendTime());
        } catch (Exception ignored) {}

        LocalDate endDate = amc.getEndDate().toInstant().atZone(zoneId).toLocalDate();
        Instant now = Instant.now();

        for (int offsetDays : config.getOffsetDays()) {
            LocalDate scheduledLocalDate = endDate.minusDays(offsetDays);
            LocalDateTime scheduledDateTime = LocalDateTime.of(scheduledLocalDate, sendTime);
            Instant scheduledInstant = scheduledDateTime.atZone(zoneId).toInstant();
            Date scheduledAt = Date.from(scheduledInstant);

            // Avoid generating reminders for past dates
            if (scheduledInstant.isBefore(now)) {
                continue;
            }

            // Duplicate prevention: check if job for this amc + offset already exists
            ReminderJob existing = reminderJobDao.findExistingJob(companyId, amc.get_id(), offsetDays);
            if (existing != null) {
                continue;
            }

            ReminderJob job = ReminderJob.builder()
                    .companyId(companyId)
                    .amcContractId(amc.get_id())
                    .customerId(amc.getCustomerId())
                    .channel(config.getChannel())
                    .scheduledAt(scheduledAt)
                    .offsetDays(offsetDays)
                    .status(ReminderJobStatus.PENDING)
                    .attemptCount(0)
                    .build();

            reminderJobDao.insert(job, userInfo);
            log.info("Created reminder job {} for AMC {} ({} days before expiry, scheduled: {})",
                    job.get_id(), amc.getAmcNumber(), offsetDays, scheduledAt);
        }
    }

    public void cancelPendingJobsForContract(String amcContractId, String companyId) {
        log.info("Cancelling all pending reminder jobs for contract {} in company {}", amcContractId, companyId);
        reminderJobDao.cancelPendingJobsForContract(amcContractId, companyId);
    }

    public PaginatedResponse<ReminderJobDto> getScheduledReminders(ReminderJobStatus status, PaginationQueryParams pagination) {
        String companyId = contextFacade.getCompanyId();
        int page = pagination.getPage();
        int size = pagination.getSize();

        List<ReminderJob> jobs = reminderJobDao.searchJobs(companyId, status, page, size);
        long total = reminderJobDao.countSearchJobs(companyId, status);

        List<ReminderJobDto> dtos = jobs.stream().map(this::mapToJobDto).toList();
        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, total);
    }

    public PaginatedResponse<NotificationLogDto> getNotificationHistory(PaginationQueryParams pagination) {
        String companyId = contextFacade.getCompanyId();
        int page = pagination.getPage();
        int size = pagination.getSize();

        List<NotificationLog> logs = notificationLogDao.findLogsForCompany(companyId, page, size);
        long total = notificationLogDao.countLogsForCompany(companyId);

        List<NotificationLogDto> dtos = logs.stream().map(this::mapToLogDto).toList();
        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, total);
    }

    public ReminderJobDto retryFailedReminder(String jobId) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        ReminderJob job = reminderJobDao.findByIdForCompany(jobId, companyId);
        if (job == null) {
            throw AmcException.notFound("Reminder job not found with id: " + jobId);
        }

        job.setStatus(ReminderJobStatus.PENDING);
        job.setAttemptCount(0);
        job.setLockedUntil(null);
        job.setNextRetryAt(null);
        job.setScheduledAt(new Date()); // run immediately

        job = reminderJobDao.update(job, userInfo);
        log.info("Job {} reset to PENDING for retry", jobId);
        return mapToJobDto(job);
    }

    public NotificationLogDto sendManualReminder(String amcContractId, ManualReminderRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        AmcContract amc = amcContractDao.findByIdForCompany(amcContractId, companyId);
        if (amc == null) {
            throw AmcException.notFound("AMC contract not found: " + amcContractId);
        }

        Customer customer = customerDao.findByIdForCompany(amc.getCustomerId(), companyId);
        if (customer == null) {
            throw AmcException.notFound("Customer not found: " + amc.getCustomerId());
        }

        ReminderChannel channel = request != null && request.getChannel() != null
                ? request.getChannel()
                : ReminderChannel.WHATSAPP;

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
        String expiryDateStr = sdf.format(amc.getEndDate());
        String amountStr = "INR " + amc.getAmount();

        String providerMessageId = null;
        NotificationProvider provider = NotificationProvider.META_WHATSAPP;
        String recipient = customer.getPhone();

        if (channel == ReminderChannel.EMAIL || (channel == ReminderChannel.BOTH && customer.getEmail() != null)) {
            provider = NotificationProvider.AWS_SES;
            recipient = customer.getEmail() != null ? customer.getEmail() : customer.getPhone();
            String subject = "AMC Renewal Reminder: Contract " + amc.getAmcNumber();
            String body = String.format("<p>Dear %s,</p><p>Your AMC contract <b>%s</b> is due for renewal on <b>%s</b>. Renewal Amount: <b>%s</b>.</p><p>Please contact us to renew.</p>",
                    customer.getName(), amc.getAmcNumber(), expiryDateStr, amountStr);
            providerMessageId = emailService.sendMessage(List.of(recipient), subject, body);
        } else {
            // Default WhatsApp
            providerMessageId = whatsAppClientService.sendTemplateReminder(
                    customer.getPhone(),
                    "amc_renewal_reminder_v1",
                    customer.getName(),
                    amc.getAmcNumber(),
                    expiryDateStr,
                    amountStr
            );
        }

        NotificationLog logEntry = NotificationLog.builder()
                .companyId(companyId)
                .customerId(customer.get_id())
                .recipient(recipient)
                .channel(channel)
                .provider(provider)
                .providerMessageId(providerMessageId)
                .templateCode("amc_renewal_reminder_v1")
                .status(NotificationStatus.SUBMITTED)
                .sentAt(new Date())
                .build();

        logEntry = notificationLogDao.insert(logEntry, userInfo);
        log.info("Manual reminder dispatched for AMC {}: providerMsgId={}", amc.getAmcNumber(), providerMessageId);
        return mapToLogDto(logEntry);
    }

    public ReminderConfig getOrCreateDefaultConfig(String companyId) {
        ReminderConfig config = reminderConfigDao.findByCompanyId(companyId);
        if (config == null) {
            UserInfo systemInfo = new UserInfo("system", "system", "System");
            config = ReminderConfig.builder()
                    .companyId(companyId)
                    .enabled(true)
                    .channel(ReminderChannel.WHATSAPP)
                    .offsetDays(List.of(30, 15, 7, 1))
                    .sendTime("09:00")
                    .templateCode("amc_renewal_reminder_v1")
                    .timezone("Asia/Kolkata")
                    .build();
            config = reminderConfigDao.insert(config, systemInfo);
        }
        return config;
    }

    private ReminderConfigDto mapToConfigDto(ReminderConfig config) {
        if (config == null) return null;
        return ReminderConfigDto.builder()
                .id(config.get_id())
                .companyId(config.getCompanyId())
                .enabled(config.isEnabled())
                .channel(config.getChannel())
                .offsetDays(config.getOffsetDays())
                .sendTime(config.getSendTime())
                .templateCode(config.getTemplateCode())
                .timezone(config.getTimezone())
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                .build();
    }

    public ReminderJobDto mapToJobDto(ReminderJob job) {
        if (job == null) return null;
        Customer c = customerDao.findByIdForCompany(job.getCustomerId(), job.getCompanyId());
        AmcContract amc = amcContractDao.findByIdForCompany(job.getAmcContractId(), job.getCompanyId());

        return ReminderJobDto.builder()
                .id(job.get_id())
                .companyId(job.getCompanyId())
                .amcContractId(job.getAmcContractId())
                .amcNumber(amc != null ? amc.getAmcNumber() : null)
                .customerId(job.getCustomerId())
                .customerName(c != null ? c.getName() : null)
                .customerPhone(c != null ? c.getPhone() : null)
                .channel(job.getChannel())
                .scheduledAt(job.getScheduledAt())
                .offsetDays(job.getOffsetDays())
                .status(job.getStatus())
                .attemptCount(job.getAttemptCount())
                .nextRetryAt(job.getNextRetryAt())
                .providerMessageId(job.getProviderMessageId())
                .lastError(job.getLastError())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }

    public NotificationLogDto mapToLogDto(NotificationLog logEntry) {
        if (logEntry == null) return null;
        return NotificationLogDto.builder()
                .id(logEntry.get_id())
                .companyId(logEntry.getCompanyId())
                .reminderJobId(logEntry.getReminderJobId())
                .customerId(logEntry.getCustomerId())
                .recipient(logEntry.getRecipient())
                .channel(logEntry.getChannel())
                .provider(logEntry.getProvider())
                .providerMessageId(logEntry.getProviderMessageId())
                .templateCode(logEntry.getTemplateCode())
                .status(logEntry.getStatus())
                .sentAt(logEntry.getSentAt())
                .deliveredAt(logEntry.getDeliveredAt())
                .failureReason(logEntry.getFailureReason())
                .createdAt(logEntry.getCreatedAt())
                .build();
    }
}
