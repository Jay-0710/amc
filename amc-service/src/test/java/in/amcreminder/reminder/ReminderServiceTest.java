package in.amcreminder.reminder;

import in.amcreminder.enums.ContractStatus;
import in.amcreminder.enums.ReminderChannel;
import in.amcreminder.enums.ReminderJobStatus;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.common.WhatsAppConsentInfo;
import in.amcreminder.model.entity.AmcContract;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.ReminderConfig;
import in.amcreminder.model.entity.ReminderJob;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.response.ReminderJobDto;
import in.amcreminder.repository.AmcContractDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.NotificationLogDao;
import in.amcreminder.repository.ReminderConfigDao;
import in.amcreminder.repository.ReminderJobDao;
import in.amcreminder.scheduler.ReminderJobScheduler;
import in.amcreminder.service.EmailService;
import in.amcreminder.service.IAmcRequestContextFacade;
import in.amcreminder.service.ReminderService;
import in.amcreminder.service.WhatsAppClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ReminderServiceTest {

    @Mock
    private ReminderConfigDao reminderConfigDao;

    @Mock
    private ReminderJobDao reminderJobDao;

    @Mock
    private NotificationLogDao notificationLogDao;

    @Mock
    private CustomerDao customerDao;

    @Mock
    private AmcContractDao amcContractDao;

    @Mock
    private WhatsAppClientService whatsAppClientService;

    @Mock
    private EmailService emailService;

    @Mock
    private IAmcRequestContextFacade contextFacade;

    @InjectMocks
    private ReminderService reminderService;

    private ReminderJobScheduler scheduler;

    private static final String COMPANY_ID = "comp-123";
    private User testUser;
    private ReminderConfig testConfig;

    @BeforeEach
    void setUp() {
        testUser = User.builder().companyId(COMPANY_ID).firstName("Admin").build();
        testUser.set_id("usr-1");

        testConfig = ReminderConfig.builder()
                .companyId(COMPANY_ID)
                .enabled(true)
                .channel(ReminderChannel.WHATSAPP)
                .offsetDays(List.of(30, 15, 7, 1))
                .sendTime("09:00")
                .timezone("Asia/Kolkata")
                .build();

        scheduler = new ReminderJobScheduler(
                reminderJobDao, amcContractDao, customerDao, notificationLogDao,
                whatsAppClientService, emailService
        );
    }

    @Test
    @DisplayName("Generate reminder jobs for all configured offset days (30, 15, 7, 1)")
    void testGenerateReminderJobs() {
        when(contextFacade.getUser()).thenReturn(testUser);
        when(reminderConfigDao.findByCompanyId(COMPANY_ID)).thenReturn(testConfig);

        Date futureEnd = Date.from(Instant.now().plus(60, ChronoUnit.DAYS));
        AmcContract amc = AmcContract.builder()
                .companyId(COMPANY_ID)
                .amcNumber("AMC0001")
                .customerId("cust-1")
                .equipmentId("equip-1")
                .endDate(futureEnd)
                .status(ContractStatus.ACTIVE)
                .reminderEnabled(true)
                .build();
        amc.set_id("amc-1");

        when(reminderJobDao.findExistingJob(eq(COMPANY_ID), eq("amc-1"), any(Integer.class))).thenReturn(null);

        reminderService.generateReminderJobsForAmc(amc);

        ArgumentCaptor<ReminderJob> jobCaptor = ArgumentCaptor.forClass(ReminderJob.class);
        verify(reminderJobDao, times(4)).insert(jobCaptor.capture(), any(UserInfo.class));

        List<ReminderJob> createdJobs = jobCaptor.getAllValues();
        assertEquals(4, createdJobs.size());
        assertEquals(30, createdJobs.get(0).getOffsetDays());
        assertEquals(15, createdJobs.get(1).getOffsetDays());
        assertEquals(7, createdJobs.get(2).getOffsetDays());
        assertEquals(1, createdJobs.get(3).getOffsetDays());
    }

    @Test
    @DisplayName("Duplicate reminder jobs are prevented when existing job is found")
    void testPreventDuplicateReminderJobs() {
        when(contextFacade.getUser()).thenReturn(testUser);
        when(reminderConfigDao.findByCompanyId(COMPANY_ID)).thenReturn(testConfig);

        Date futureEnd = Date.from(Instant.now().plus(60, ChronoUnit.DAYS));
        AmcContract amc = AmcContract.builder()
                .companyId(COMPANY_ID)
                .amcNumber("AMC0001")
                .customerId("cust-1")
                .equipmentId("equip-1")
                .endDate(futureEnd)
                .status(ContractStatus.ACTIVE)
                .reminderEnabled(true)
                .build();
        amc.set_id("amc-1");

        // Simulate 30-day job already exists
        when(reminderJobDao.findExistingJob(COMPANY_ID, "amc-1", 30))
                .thenReturn(ReminderJob.builder().offsetDays(30).build());
        when(reminderJobDao.findExistingJob(COMPANY_ID, "amc-1", 15)).thenReturn(null);
        when(reminderJobDao.findExistingJob(COMPANY_ID, "amc-1", 7)).thenReturn(null);
        when(reminderJobDao.findExistingJob(COMPANY_ID, "amc-1", 1)).thenReturn(null);

        reminderService.generateReminderJobsForAmc(amc);

        // Only 3 new jobs should be inserted
        verify(reminderJobDao, times(3)).insert(any(ReminderJob.class), any(UserInfo.class));
    }

    @Test
    @DisplayName("Failed reminder job can be retried and reset to PENDING")
    void testRetryFailedReminder() {
        when(contextFacade.getCompanyId()).thenReturn(COMPANY_ID);
        when(contextFacade.getUser()).thenReturn(testUser);

        ReminderJob failedJob = ReminderJob.builder()
                .companyId(COMPANY_ID)
                .amcContractId("amc-1")
                .customerId("cust-1")
                .status(ReminderJobStatus.FAILED)
                .attemptCount(3)
                .lastError("Timeout")
                .build();
        failedJob.set_id("job-failed");

        when(reminderJobDao.findByIdForCompany("job-failed", COMPANY_ID)).thenReturn(failedJob);
        when(reminderJobDao.update(any(ReminderJob.class), any(UserInfo.class))).thenAnswer(i -> i.getArgument(0));

        ReminderJobDto retried = reminderService.retryFailedReminder("job-failed");

        assertEquals(ReminderJobStatus.PENDING, retried.getStatus());
        assertEquals(0, retried.getAttemptCount());
        assertNull(retried.getNextRetryAt());
    }

    @Test
    @DisplayName("Scheduler skips customers who opted out of communications")
    void testSchedulerSkipsOptedOutCustomers() {
        ReminderJob job = ReminderJob.builder()
                .companyId(COMPANY_ID)
                .amcContractId("amc-1")
                .customerId("cust-1")
                .channel(ReminderChannel.WHATSAPP)
                .status(ReminderJobStatus.PROCESSING)
                .build();
        job.set_id("job-1");

        AmcContract amc = AmcContract.builder()
                .companyId(COMPANY_ID)
                .amcNumber("AMC0001")
                .customerId("cust-1")
                .endDate(new Date())
                .amount(new BigDecimal("5000.00"))
                .status(ContractStatus.ACTIVE)
                .reminderEnabled(true)
                .build();

        Customer customer = Customer.builder()
                .companyId(COMPANY_ID)
                .name("Opted Out Customer")
                .phone("9876543210")
                .whatsAppConsent(WhatsAppConsentInfo.builder().consented(false).build()) // opted out!
                .build();

        when(amcContractDao.findByIdForCompany("amc-1", COMPANY_ID)).thenReturn(amc);
        when(customerDao.findByIdForCompany("cust-1", COMPANY_ID)).thenReturn(customer);

        scheduler.processSingleJob(job);

        // Job marked SKIPPED, no message dispatched
        assertEquals(ReminderJobStatus.SKIPPED, job.getStatus());
        assertEquals("Customer opted out", job.getLastError());
        verify(whatsAppClientService, never()).sendTemplateReminder(any(), any(), any(), any(), any(), any());
        verify(reminderJobDao).update(eq(job), any(UserInfo.class));
    }
}
