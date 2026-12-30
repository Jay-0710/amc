package in.amcreminder.service;

import in.amcreminder.enums.BusinessModule;
import in.amcreminder.enums.CompanyProfileState;
import in.amcreminder.enums.UserRole;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.model.entity.Company;
import in.amcreminder.model.entity.SubscriptionPlanDefinition;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.CreateEmployeeRequest;
import in.amcreminder.model.request.CreateSubscriptionPlanRequest;
import in.amcreminder.model.request.UpdateEmployeeRequest;
import in.amcreminder.model.response.CompanyDto;
import in.amcreminder.model.response.SubscriptionPlanDto;
import in.amcreminder.model.response.SuperAdminDashboardDto;
import in.amcreminder.model.response.TenantDetailDto;
import in.amcreminder.model.response.UserDto;
import in.amcreminder.repository.AmcContractDao;
import in.amcreminder.repository.CompanyDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.EquipmentDao;
import in.amcreminder.repository.SubscriptionPlanDao;
import in.amcreminder.repository.UserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EmployeeAndSuperAdminTest {

    @Mock
    private UserDao userDao;

    @Mock
    private CompanyDao companyDao;

    @Mock
    private CustomerDao customerDao;

    @Mock
    private EquipmentDao equipmentDao;

    @Mock
    private AmcContractDao amcContractDao;

    @Mock
    private SubscriptionPlanDao subscriptionPlanDao;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private IAmcRequestContextFacade contextFacade;

    @InjectMocks
    private EmployeeService employeeService;

    @InjectMocks
    private SuperAdminService superAdminService;

    private User adminUser;
    private User superAdminUser;
    private Company testCompany;

    @BeforeEach
    void setUp() {
        testCompany = Company.builder()
                .businessName("Apex Cooling")
                .email("admin@apexcooling.in")
                .active(true)
                .profileState(CompanyProfileState.ACTIVE)
                .enabledModules(Set.of(BusinessModule.SERVICE_AMC))
                .build();
        testCompany.set_id("comp-001");

        adminUser = User.builder()
                .email("admin@apexcooling.in")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.ADMIN)
                .companyId("comp-001")
                .active(true)
                .build();
        adminUser.set_id("user-admin");

        superAdminUser = User.builder()
                .email("superadmin@localbiz.io")
                .firstName("Super")
                .lastName("Admin")
                .role(UserRole.SUPER_ADMIN)
                .active(true)
                .build();
        superAdminUser.set_id("user-superadmin");
    }

    @Test
    @DisplayName("Admin can create employee with scoped companyId and EMPLOYEE role")
    void testCreateEmployeeSuccess() {
        when(contextFacade.getCompanyId()).thenReturn("comp-001");
        when(contextFacade.getUser()).thenReturn(adminUser);
        when(userDao.existsByEmail("tech@apexcooling.in")).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encodedPassword");

        User savedEmployee = User.builder()
                .companyId("comp-001")
                .email("tech@apexcooling.in")
                .firstName("Ramesh")
                .lastName("Kumar")
                .role(UserRole.EMPLOYEE)
                .permissions(Set.of("SERVICE_REQUEST_VIEW", "SERVICE_REQUEST_UPDATE"))
                .active(true)
                .build();
        savedEmployee.set_id("emp-101");

        when(userDao.insert(any(User.class), any())).thenReturn(savedEmployee);

        CreateEmployeeRequest request = CreateEmployeeRequest.builder()
                .firstName("Ramesh")
                .lastName("Kumar")
                .email("tech@apexcooling.in")
                .phone("9876543210")
                .password("Password123")
                .permissions(Set.of("SERVICE_REQUEST_VIEW", "SERVICE_REQUEST_UPDATE"))
                .build();

        UserDto dto = employeeService.createEmployee(request);

        assertNotNull(dto);
        assertEquals(UserRole.EMPLOYEE, dto.getRole());
        assertEquals("comp-001", dto.getCompanyId());
        assertTrue(dto.getPermissions().contains("SERVICE_REQUEST_VIEW"));
    }

    @Test
    @DisplayName("Non-Admin user cannot create employee accounts")
    void testNonAdminCannotCreateEmployee() {
        User staffUser = User.builder()
                .role(UserRole.EMPLOYEE)
                .companyId("comp-001")
                .build();

        when(contextFacade.getUser()).thenReturn(staffUser);

        CreateEmployeeRequest request = CreateEmployeeRequest.builder()
                .firstName("Ramesh")
                .email("test@apexcooling.in")
                .password("Password123")
                .build();

        assertThrows(AmcException.class, () -> employeeService.createEmployee(request));
    }

    @Test
    @DisplayName("Super Admin dashboard calculates platform KPIs across all tenants")
    void testSuperAdminDashboard() {
        when(contextFacade.getUser()).thenReturn(superAdminUser);
        when(companyDao.findAll()).thenReturn(List.of(testCompany));
        when(userDao.count(any(org.springframework.data.mongodb.core.query.Query.class))).thenReturn(5L);
        when(customerDao.count(any(org.springframework.data.mongodb.core.query.Query.class))).thenReturn(25L);

        SuperAdminDashboardDto dashboard = superAdminService.getDashboard();

        assertNotNull(dashboard);
        assertEquals(1, dashboard.getTotalTenants());
        assertEquals(1, dashboard.getActiveTenants());
        assertEquals(5, dashboard.getTotalUsers());
        assertEquals(25, dashboard.getTotalCustomers());
    }

    @Test
    @DisplayName("Super Admin can toggle tenant module entitlements")
    void testSuperAdminUpdateTenantModules() {
        when(contextFacade.getUser()).thenReturn(superAdminUser);
        when(companyDao.findById("comp-001")).thenReturn(testCompany);
        when(companyDao.update(any(Company.class), any())).thenAnswer(i -> i.getArgument(0));

        CompanyDto updated = superAdminService.updateTenantModules("comp-001", Set.of(BusinessModule.SERVICE_AMC, BusinessModule.ORDER_DELIVERY));

        assertNotNull(updated);
        assertTrue(updated.getEnabledModules().contains(BusinessModule.ORDER_DELIVERY));
        assertTrue(updated.getEnabledModules().contains(BusinessModule.SERVICE_AMC));
    }

    @Test
    @DisplayName("Super Admin can suspend tenant")
    void testSuperAdminSuspendTenant() {
        when(contextFacade.getUser()).thenReturn(superAdminUser);
        when(companyDao.findById("comp-001")).thenReturn(testCompany);
        when(companyDao.update(any(Company.class), any())).thenAnswer(i -> i.getArgument(0));

        CompanyDto updated = superAdminService.updateTenantStatus("comp-001", CompanyProfileState.SUSPENDED, false);

        assertNotNull(updated);
        assertEquals(CompanyProfileState.SUSPENDED, updated.getProfileState());
        assertFalse(updated.isActive());
    }

    @Test
    @DisplayName("Ordinary user cannot access Super Admin functionality")
    void testOrdinaryUserDeniedSuperAdminAccess() {
        when(contextFacade.getUser()).thenReturn(adminUser);

        assertThrows(AmcException.class, () -> superAdminService.getDashboard());
    }
}
