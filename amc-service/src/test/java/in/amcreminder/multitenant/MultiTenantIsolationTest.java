package in.amcreminder.multitenant;

import in.amcreminder.enums.ContractType;
import in.amcreminder.enums.EquipmentCategory;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.model.entity.AmcContract;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.Equipment;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.CreateAmcRequest;
import in.amcreminder.model.request.CreateEquipmentRequest;
import in.amcreminder.repository.AmcContractDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.DeliveryOrderDao;
import in.amcreminder.repository.EquipmentDao;
import in.amcreminder.repository.OrderDao;
import in.amcreminder.repository.ServiceRequestDao;
import in.amcreminder.repository.UserDao;
import in.amcreminder.service.AmcService;
import in.amcreminder.service.CustomerService;
import in.amcreminder.service.EquipmentService;
import in.amcreminder.service.IAmcRequestContextFacade;
import in.amcreminder.service.OrderService;
import in.amcreminder.service.ReminderService;
import in.amcreminder.service.ServiceRequestService;
import in.amcreminder.service.WaterDeliveryService;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MultiTenantIsolationTest {

    @Mock
    private CustomerDao customerDao;

    @Mock
    private EquipmentDao equipmentDao;

    @Mock
    private AmcContractDao amcContractDao;

    @Mock
    private ServiceRequestDao serviceRequestDao;

    @Mock
    private OrderDao orderDao;

    @Mock
    private DeliveryOrderDao deliveryOrderDao;

    @Mock
    private UserDao userDao;

    @Mock
    private ReminderService reminderService;

    @Mock
    private IAmcRequestContextFacade contextFacade;

    @InjectMocks
    private CustomerService customerService;

    @InjectMocks
    private EquipmentService equipmentService;

    @InjectMocks
    private AmcService amcService;

    @InjectMocks
    private ServiceRequestService serviceRequestService;

    @InjectMocks
    private OrderService orderService;

    @InjectMocks
    private WaterDeliveryService waterDeliveryService;

    private static final String COMPANY_A = "comp-aaa";
    private static final String COMPANY_B = "comp-bbb";

    private User userCompanyA;

    @BeforeEach
    void setUp() {
        userCompanyA = User.builder()
                .companyId(COMPANY_A)
                .email("admin@companya.com")
                .firstName("Alice")
                .build();
        userCompanyA.set_id("user-a");

        when(contextFacade.getCompanyId()).thenReturn(COMPANY_A);
    }

    @Test
    @DisplayName("Company A cannot fetch Company B's customer (throws not found)")
    void testCompanyACannotAccessCompanyBCustomer() {
        when(customerDao.findByIdForCompany("cust-b-1", COMPANY_A)).thenReturn(null);

        AmcException exception = assertThrows(AmcException.class, () -> {
            customerService.getCustomerById("cust-b-1");
        });

        assertEquals(404, exception.getErrorType().getHttpStatus().value());
    }

    @Test
    @DisplayName("Company A cannot fetch Company B's equipment (throws not found)")
    void testCompanyACannotAccessCompanyBEquipment() {
        when(equipmentDao.findByIdForCompany("equip-b-1", COMPANY_A)).thenReturn(null);

        AmcException exception = assertThrows(AmcException.class, () -> {
            equipmentService.getEquipmentById("equip-b-1");
        });

        assertEquals(404, exception.getErrorType().getHttpStatus().value());
    }

    @Test
    @DisplayName("Company A cannot fetch Company B's AMC contract (throws not found)")
    void testCompanyACannotAccessCompanyBAmc() {
        when(amcContractDao.findByIdForCompany("amc-b-1", COMPANY_A)).thenReturn(null);

        AmcException exception = assertThrows(AmcException.class, () -> {
            amcService.getAmcById("amc-b-1");
        });

        assertEquals(404, exception.getErrorType().getHttpStatus().value());
    }

    @Test
    @DisplayName("Company A cannot fetch Company B's service request (throws not found)")
    void testCompanyACannotAccessCompanyBServiceRequest() {
        when(serviceRequestDao.findByIdForCompany("sr-b-1", COMPANY_A)).thenReturn(null);

        AmcException exception = assertThrows(AmcException.class, () -> {
            serviceRequestService.getServiceRequestById("sr-b-1");
        });

        assertEquals(404, exception.getErrorType().getHttpStatus().value());
    }

    @Test
    @DisplayName("Company A cannot fetch Company B's order (throws not found)")
    void testCompanyACannotAccessCompanyBOrder() {
        when(orderDao.findByIdForCompany("order-b-1", COMPANY_A)).thenReturn(null);

        AmcException exception = assertThrows(AmcException.class, () -> {
            orderService.getOrderById("order-b-1");
        });

        assertEquals(404, exception.getErrorType().getHttpStatus().value());
    }

    @Test
    @DisplayName("Company A cannot fetch Company B's delivery order (throws not found)")
    void testCompanyACannotAccessCompanyBDeliveryOrder() {
        when(deliveryOrderDao.findByIdForCompany("del-b-1", COMPANY_A)).thenReturn(null);

        AmcException exception = assertThrows(AmcException.class, () -> {
            waterDeliveryService.getDeliveryById("del-b-1");
        });

        assertEquals(404, exception.getErrorType().getHttpStatus().value());
    }

    @Test
    @DisplayName("Equipment creation for non-existent customer in tenant throws 404")
    void testRejectEquipmentForCrossTenantCustomer() {
        when(customerDao.findByIdForCompany("cust-b-1", COMPANY_A)).thenReturn(null);
        when(contextFacade.getUser()).thenReturn(userCompanyA);

        CreateEquipmentRequest request = CreateEquipmentRequest.builder()
                .customerId("cust-b-1")
                .category(EquipmentCategory.AC)
                .brand("LG")
                .build();

        AmcException exception = assertThrows(AmcException.class, () -> {
            equipmentService.createEquipment(request);
        });

        assertEquals(404, exception.getErrorType().getHttpStatus().value());
        verify(equipmentDao, never()).insert(any(), any());
    }

    @Test
    @DisplayName("AMC creation rejects equipment belonging to another customer")
    void testRejectAmcWhenEquipmentBelongsToDifferentCustomer() {
        Date startDate = new Date();
        Date endDate = Date.from(Instant.now().plus(365, ChronoUnit.DAYS));

        Customer customerA = Customer.builder().name("Customer A").build();
        customerA.set_id("cust-a-1");

        Equipment equipmentOfCustomerX = Equipment.builder()
                .customerId("cust-other-999")
                .category(EquipmentCategory.AC)
                .build();
        equipmentOfCustomerX.set_id("equip-x-1");

        when(customerDao.findByIdForCompany("cust-a-1", COMPANY_A)).thenReturn(customerA);
        when(equipmentDao.findByIdForCompany("equip-x-1", COMPANY_A)).thenReturn(equipmentOfCustomerX);
        when(contextFacade.getUser()).thenReturn(userCompanyA);

        CreateAmcRequest request = CreateAmcRequest.builder()
                .customerId("cust-a-1")
                .equipmentId("equip-x-1")
                .contractType(ContractType.COMPREHENSIVE)
                .startDate(startDate)
                .endDate(endDate)
                .amount(new BigDecimal("5000.00"))
                .build();

        AmcException exception = assertThrows(AmcException.class, () -> {
            amcService.createAmc(request);
        });

        assertEquals(400, exception.getErrorType().getHttpStatus().value());
        verify(amcContractDao, never()).insert(any(), any());
    }
}
