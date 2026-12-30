package in.amcreminder.service;

import in.amcreminder.enums.ContractStatus;
import in.amcreminder.enums.EquipmentCategory;
import in.amcreminder.enums.ServicePriority;
import in.amcreminder.enums.ServiceRequestStatus;
import in.amcreminder.enums.UserRole;
import in.amcreminder.enums.VisitStatus;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.model.entity.AmcContract;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.Equipment;
import in.amcreminder.model.entity.ServiceRequest;
import in.amcreminder.model.entity.ServiceVisit;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.AssignServiceRequest;
import in.amcreminder.model.request.CompleteServiceRequest;
import in.amcreminder.model.request.CreateServiceRequest;
import in.amcreminder.model.request.CreateServiceVisitRequest;
import in.amcreminder.model.response.ServiceRequestDto;
import in.amcreminder.model.response.ServiceVisitDto;
import in.amcreminder.repository.AmcContractDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.EquipmentDao;
import in.amcreminder.repository.ServiceRequestDao;
import in.amcreminder.repository.ServiceVisitDao;
import in.amcreminder.repository.UserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ServiceRequestAndVisitTest {

    @Mock
    private ServiceRequestDao serviceRequestDao;

    @Mock
    private ServiceVisitDao serviceVisitDao;

    @Mock
    private CustomerDao customerDao;

    @Mock
    private EquipmentDao equipmentDao;

    @Mock
    private UserDao userDao;

    @Mock
    private AmcContractDao amcContractDao;

    @Mock
    private IAmcRequestContextFacade contextFacade;

    @InjectMocks
    private ServiceRequestService serviceRequestService;

    @InjectMocks
    private ServiceVisitService serviceVisitService;

    private User adminUser;
    private User technicianUser;
    private Customer customer;
    private Equipment equipment;
    private AmcContract amcContract;

    @BeforeEach
    void setUp() {
        adminUser = User.builder().companyId("comp-001").firstName("Admin").role(UserRole.ADMIN).build();
        adminUser.set_id("user-admin");

        technicianUser = User.builder().companyId("comp-001").firstName("Amit").lastName("Sharma").role(UserRole.EMPLOYEE).build();
        technicianUser.set_id("tech-101");

        customer = Customer.builder().companyId("comp-001").name("Rajesh Gupta").phone("9876543210").build();
        customer.set_id("cust-001");

        equipment = Equipment.builder().companyId("comp-001").customerId("cust-001").category(EquipmentCategory.AC).brand("Daikin").model("Inverter 1.5T").build();
        equipment.set_id("eq-001");

        amcContract = AmcContract.builder()
                .companyId("comp-001")
                .customerId("cust-001")
                .equipmentId("eq-001")
                .numberOfVisits(4)
                .completedVisits(1)
                .remainingVisits(3)
                .status(ContractStatus.ACTIVE)
                .build();
        amcContract.set_id("amc-001");
    }

    @Test
    @DisplayName("Create service request succeeds and sets auto-generated SR number")
    void testCreateServiceRequestSuccess() {
        when(contextFacade.getCompanyId()).thenReturn("comp-001");
        when(contextFacade.getUser()).thenReturn(adminUser);
        when(customerDao.findByIdForCompany("cust-001", "comp-001")).thenReturn(customer);
        when(equipmentDao.findByIdForCompany("eq-001", "comp-001")).thenReturn(equipment);
        when(serviceRequestDao.generateServiceRequestNumber("comp-001")).thenReturn("SR001");

        ServiceRequest saved = ServiceRequest.builder()
                .companyId("comp-001")
                .serviceRequestNumber("SR001")
                .customerId("cust-001")
                .equipmentId("eq-001")
                .serviceType("Cooling Issue")
                .issueDescription("AC not cooling properly")
                .servicePriority(ServicePriority.HIGH)
                .serviceStatus(ServiceRequestStatus.OPEN)
                .estimatedCost(BigDecimal.valueOf(800))
                .build();
        saved.set_id("sr-101");

        when(serviceRequestDao.insert(any(ServiceRequest.class), any())).thenReturn(saved);

        CreateServiceRequest request = CreateServiceRequest.builder()
                .customerId("cust-001")
                .equipmentId("eq-001")
                .serviceType("Cooling Issue")
                .issueDescription("AC not cooling properly")
                .servicePriority(ServicePriority.HIGH)
                .estimatedCost(BigDecimal.valueOf(800))
                .build();

        ServiceRequestDto dto = serviceRequestService.createServiceRequest(request);

        assertNotNull(dto);
        assertEquals("SR001", dto.getServiceRequestNumber());
        assertEquals("Rajesh Gupta", dto.getCustomerName());
        assertEquals(ServiceRequestStatus.OPEN, dto.getServiceStatus());
    }

    @Test
    @DisplayName("Assigning technician transitions status to ASSIGNED")
    void testAssignTechnician() {
        when(contextFacade.getCompanyId()).thenReturn("comp-001");
        when(contextFacade.getUser()).thenReturn(adminUser);

        ServiceRequest sr = ServiceRequest.builder()
                .companyId("comp-001")
                .serviceRequestNumber("SR001")
                .customerId("cust-001")
                .equipmentId("eq-001")
                .serviceStatus(ServiceRequestStatus.OPEN)
                .build();
        sr.set_id("sr-101");

        when(serviceRequestDao.findByIdForCompany("sr-101", "comp-001")).thenReturn(sr);
        when(userDao.findEmployeeByIdForCompany("tech-101", "comp-001")).thenReturn(technicianUser);
        when(serviceRequestDao.update(any(ServiceRequest.class), any())).thenAnswer(i -> i.getArgument(0));

        when(customerDao.findByIdForCompany("cust-001", "comp-001")).thenReturn(customer);
        when(equipmentDao.findByIdForCompany("eq-001", "comp-001")).thenReturn(equipment);

        ServiceRequestDto updated = serviceRequestService.assignTechnician("sr-101", AssignServiceRequest.builder().assignedUserId("tech-101").build());

        assertNotNull(updated);
        assertEquals(ServiceRequestStatus.ASSIGNED, updated.getServiceStatus());
        assertEquals("tech-101", updated.getAssignedUserId());
        assertEquals("Amit Sharma", updated.getAssignedUserName());
    }

    @Test
    @DisplayName("Complete service request updates status and increments linked AMC completed visits")
    void testCompleteServiceRequestWithAmc() {
        when(contextFacade.getCompanyId()).thenReturn("comp-001");
        when(contextFacade.getUser()).thenReturn(adminUser);

        ServiceRequest sr = ServiceRequest.builder()
                .companyId("comp-001")
                .serviceRequestNumber("SR001")
                .customerId("cust-001")
                .equipmentId("eq-001")
                .amcContractId("amc-001")
                .serviceStatus(ServiceRequestStatus.IN_PROGRESS)
                .build();
        sr.set_id("sr-101");

        when(serviceRequestDao.findByIdForCompany("sr-101", "comp-001")).thenReturn(sr);
        when(serviceRequestDao.update(any(ServiceRequest.class), any())).thenAnswer(i -> i.getArgument(0));
        when(amcContractDao.findByIdForCompany("amc-001", "comp-001")).thenReturn(amcContract);
        when(amcContractDao.update(any(AmcContract.class), any())).thenAnswer(i -> i.getArgument(0));

        when(customerDao.findByIdForCompany("cust-001", "comp-001")).thenReturn(customer);
        when(equipmentDao.findByIdForCompany("eq-001", "comp-001")).thenReturn(equipment);

        CompleteServiceRequest req = CompleteServiceRequest.builder()
                .resolutionNotes("Filter cleaned, gas pressure verified")
                .actualCost(BigDecimal.valueOf(500))
                .build();

        ServiceRequestDto completed = serviceRequestService.completeServiceRequest("sr-101", req);

        assertNotNull(completed);
        assertEquals(ServiceRequestStatus.COMPLETED, completed.getServiceStatus());
        assertEquals(2, amcContract.getCompletedVisits());
        assertEquals(2, amcContract.getRemainingVisits());
    }

    @Test
    @DisplayName("Service visit creation increments SR visitCount")
    void testCreateServiceVisit() {
        when(contextFacade.getCompanyId()).thenReturn("comp-001");
        when(contextFacade.getUser()).thenReturn(adminUser);

        ServiceRequest sr = ServiceRequest.builder()
                .companyId("comp-001")
                .serviceRequestNumber("SR001")
                .customerId("cust-001")
                .equipmentId("eq-001")
                .visitCount(0)
                .build();
        sr.set_id("sr-101");

        when(serviceRequestDao.findByIdForCompany("sr-101", "comp-001")).thenReturn(sr);
        when(userDao.findEmployeeByIdForCompany("tech-101", "comp-001")).thenReturn(technicianUser);
        when(serviceVisitDao.countVisitsForRequest("sr-101", "comp-001")).thenReturn(0L);

        ServiceVisit savedVisit = ServiceVisit.builder()
                .companyId("comp-001")
                .serviceRequestId("sr-101")
                .employeeUserId("tech-101")
                .employeeName("Amit Sharma")
                .visitNumber(1)
                .workDescription("Gas refilling done")
                .serviceCharge(BigDecimal.valueOf(650))
                .visitStatus(VisitStatus.COMPLETED)
                .build();
        savedVisit.set_id("visit-001");

        when(serviceVisitDao.insert(any(ServiceVisit.class), any())).thenReturn(savedVisit);
        when(serviceRequestDao.update(any(ServiceRequest.class), any())).thenAnswer(i -> i.getArgument(0));

        CreateServiceVisitRequest request = CreateServiceVisitRequest.builder()
                .serviceRequestId("sr-101")
                .employeeUserId("tech-101")
                .workDescription("Gas refilling done")
                .serviceCharge(BigDecimal.valueOf(650))
                .visitStatus(VisitStatus.COMPLETED)
                .build();

        ServiceVisitDto visitDto = serviceVisitService.createVisit(request);

        assertNotNull(visitDto);
        assertEquals(1, visitDto.getVisitNumber());
        assertEquals(1, sr.getVisitCount());
        assertEquals(BigDecimal.valueOf(650), sr.getActualCost());
    }
}
