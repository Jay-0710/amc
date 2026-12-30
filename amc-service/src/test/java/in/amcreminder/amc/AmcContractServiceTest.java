package in.amcreminder.amc;

import in.amcreminder.enums.ContractStatus;
import in.amcreminder.enums.ContractType;
import in.amcreminder.enums.RenewalStatus;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.AmcContract;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.Equipment;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.CreateAmcRequest;
import in.amcreminder.model.request.RenewAmcRequest;
import in.amcreminder.model.response.AmcContractDto;
import in.amcreminder.repository.AmcContractDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.EquipmentDao;
import in.amcreminder.service.AmcService;
import in.amcreminder.service.IAmcRequestContextFacade;
import in.amcreminder.service.ReminderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AmcContractServiceTest {

    @Mock
    private AmcContractDao amcContractDao;

    @Mock
    private CustomerDao customerDao;

    @Mock
    private EquipmentDao equipmentDao;

    @Mock
    private ReminderService reminderService;

    @Mock
    private IAmcRequestContextFacade contextFacade;

    @InjectMocks
    private AmcService amcService;

    private static final String COMPANY_ID = "comp-123";
    private User testUser;
    private Customer testCustomer;
    private Equipment testEquipment;

    @BeforeEach
    void setUp() {
        testUser = User.builder().companyId(COMPANY_ID).firstName("Admin").build();
        testUser.set_id("usr-1");

        testCustomer = Customer.builder().companyId(COMPANY_ID).name("Acme Corp").phone("9876543210").build();
        testCustomer.set_id("cust-1");

        testEquipment = Equipment.builder().companyId(COMPANY_ID).customerId("cust-1").brand("BlueStar").build();
        testEquipment.set_id("equip-1");

        when(contextFacade.getCompanyId()).thenReturn(COMPANY_ID);
        when(contextFacade.getUser()).thenReturn(testUser);
    }

    @Test
    @DisplayName("Successfully create AMC contract and trigger reminder generation")
    void testCreateAmcSuccess() {
        Date startDate = new Date();
        Date endDate = Date.from(Instant.now().plus(365, ChronoUnit.DAYS));

        CreateAmcRequest request = CreateAmcRequest.builder()
                .customerId("cust-1")
                .equipmentId("equip-1")
                .contractType(ContractType.COMPREHENSIVE)
                .startDate(startDate)
                .endDate(endDate)
                .amount(new BigDecimal("12000.00"))
                .currency("INR")
                .reminderEnabled(true)
                .build();

        when(customerDao.findByIdForCompany("cust-1", COMPANY_ID)).thenReturn(testCustomer);
        when(equipmentDao.findByIdForCompany("equip-1", COMPANY_ID)).thenReturn(testEquipment);
        when(amcContractDao.generateAmcNumber(COMPANY_ID)).thenReturn("AMC0001");

        when(amcContractDao.insert(any(AmcContract.class), any(UserInfo.class))).thenAnswer(invocation -> {
            AmcContract contract = invocation.getArgument(0);
            contract.set_id("amc-001");
            return contract;
        });

        AmcContractDto result = amcService.createAmc(request);

        assertNotNull(result);
        assertEquals("amc-001", result.getId());
        assertEquals("AMC0001", result.getAmcNumber());
        assertEquals(ContractStatus.ACTIVE, result.getStatus());
        verify(reminderService).generateReminderJobsForAmc(any(AmcContract.class));
    }

    @Test
    @DisplayName("Creating AMC with invalid dates (start date after end date) throws 400 Bad Request")
    void testCreateAmcInvalidDatesRejected() {
        Date startDate = Date.from(Instant.now().plus(10, ChronoUnit.DAYS));
        Date endDate = new Date(); // past

        CreateAmcRequest request = CreateAmcRequest.builder()
                .customerId("cust-1")
                .equipmentId("equip-1")
                .contractType(ContractType.COMPREHENSIVE)
                .startDate(startDate)
                .endDate(endDate)
                .amount(new BigDecimal("12000.00"))
                .build();

        when(customerDao.findByIdForCompany("cust-1", COMPANY_ID)).thenReturn(testCustomer);
        when(equipmentDao.findByIdForCompany("equip-1", COMPANY_ID)).thenReturn(testEquipment);

        AmcException ex = assertThrows(AmcException.class, () -> amcService.createAmc(request));
        assertEquals(400, ex.getErrorType().getHttpStatus().value());
    }

    @Test
    @DisplayName("Non-destructive renewal creates a brand new contract and preserves old contract history")
    void testRenewAmcNonDestructive() {
        Date originalStart = Date.from(Instant.now().minus(365, ChronoUnit.DAYS));
        Date originalEnd = new Date();

        AmcContract oldContract = AmcContract.builder()
                .companyId(COMPANY_ID)
                .amcNumber("AMC0001")
                .customerId("cust-1")
                .equipmentId("equip-1")
                .contractType(ContractType.COMPREHENSIVE)
                .startDate(originalStart)
                .endDate(originalEnd)
                .amount(new BigDecimal("10000.00"))
                .currency("INR")
                .status(ContractStatus.ACTIVE)
                .renewalStatus(RenewalStatus.NOT_CONTACTED)
                .build();
        oldContract.set_id("amc-001");

        when(amcContractDao.findByIdForCompany("amc-001", COMPANY_ID)).thenReturn(oldContract);

        Date renewalStart = originalEnd;
        Date renewalEnd = Date.from(Instant.now().plus(365, ChronoUnit.DAYS));
        RenewAmcRequest renewRequest = RenewAmcRequest.builder()
                .startDate(renewalStart)
                .endDate(renewalEnd)
                .amount(new BigDecimal("12500.00"))
                .build();

        when(amcContractDao.generateAmcNumber(COMPANY_ID)).thenReturn("AMC0002");
        when(amcContractDao.insert(any(AmcContract.class), any(UserInfo.class))).thenAnswer(invocation -> {
            AmcContract newC = invocation.getArgument(0);
            newC.set_id("amc-002");
            return newC;
        });

        when(customerDao.findByIdForCompany("cust-1", COMPANY_ID)).thenReturn(testCustomer);
        when(equipmentDao.findByIdForCompany("equip-1", COMPANY_ID)).thenReturn(testEquipment);

        AmcContractDto newDto = amcService.renewAmc("amc-001", renewRequest);

        // Verify new contract created
        assertNotNull(newDto);
        assertEquals("amc-002", newDto.getId());
        assertEquals("AMC0002", newDto.getAmcNumber());
        assertEquals("amc-001", newDto.getPreviousContractId());
        assertEquals(new BigDecimal("12500.00"), newDto.getAmount());

        // Verify old contract is updated with link, but original financial amounts and dates are preserved
        assertEquals("amc-002", oldContract.getRenewedContractId());
        assertEquals(RenewalStatus.RENEWED, oldContract.getRenewalStatus());
        assertEquals(ContractStatus.EXPIRED, oldContract.getStatus());
        assertEquals(new BigDecimal("10000.00"), oldContract.getAmount()); // amount preserved!
        assertEquals(originalStart, oldContract.getStartDate()); // start date preserved!
        assertEquals(originalEnd, oldContract.getEndDate()); // end date preserved!

        verify(amcContractDao).update(eq(oldContract), any());
        verify(reminderService).cancelPendingJobsForContract("amc-001", COMPANY_ID);
        verify(reminderService).generateReminderJobsForAmc(any());
    }

    @Test
    @DisplayName("Cancelling AMC marks it CANCELLED and cancels all pending reminder jobs")
    void testCancelAmcCancelsPendingReminders() {
        AmcContract contract = AmcContract.builder()
                .companyId(COMPANY_ID)
                .amcNumber("AMC0001")
                .customerId("cust-1")
                .equipmentId("equip-1")
                .status(ContractStatus.ACTIVE)
                .build();
        contract.set_id("amc-001");

        when(amcContractDao.findByIdForCompany("amc-001", COMPANY_ID)).thenReturn(contract);
        when(customerDao.findByIdForCompany("cust-1", COMPANY_ID)).thenReturn(testCustomer);
        when(equipmentDao.findByIdForCompany("equip-1", COMPANY_ID)).thenReturn(testEquipment);
        when(amcContractDao.update(any(), any())).thenAnswer(inv -> inv.getArgument(0));

        AmcContractDto result = amcService.cancelAmc("amc-001");

        assertEquals(ContractStatus.CANCELLED, result.getStatus());
        verify(reminderService).cancelPendingJobsForContract("amc-001", COMPANY_ID);
        verify(amcContractDao).update(eq(contract), any());
    }
}
