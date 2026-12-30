package in.amcreminder.service;

import in.amcreminder.enums.BusinessModule;
import in.amcreminder.enums.CompanyProfileState;
import in.amcreminder.enums.ContractStatus;
import in.amcreminder.enums.UserRole;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.Company;
import in.amcreminder.model.entity.SubscriptionPlanDefinition;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.CreateSubscriptionPlanRequest;
import in.amcreminder.model.request.UpdateSubscriptionPlanRequest;
import in.amcreminder.model.response.CompanyDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.model.response.SubscriptionPlanDto;
import in.amcreminder.model.response.SuperAdminDashboardDto;
import in.amcreminder.model.response.TenantDetailDto;
import in.amcreminder.repository.AmcContractDao;
import in.amcreminder.repository.CompanyDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.EquipmentDao;
import in.amcreminder.repository.SubscriptionPlanDao;
import in.amcreminder.repository.UserDao;
import in.amcreminder.util.CompanyDtoMapper;
import in.amcreminder.util.PaginatedResponseUtil;
import in.amcreminder.util.UserDtoMapper;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SuperAdminService {

    private final CompanyDao companyDao;
    private final UserDao userDao;
    private final CustomerDao customerDao;
    private final EquipmentDao equipmentDao;
    private final AmcContractDao amcContractDao;
    private final SubscriptionPlanDao subscriptionPlanDao;
    private final IAmcRequestContextFacade contextFacade;

    public SuperAdminDashboardDto getDashboard() {
        validateSuperAdmin();

        List<Company> allCompanies = companyDao.findAll();
        long totalTenants = allCompanies.size();
        long activeTenants = allCompanies.stream().filter(Company::isActive).count();
        long suspendedTenants = allCompanies.stream().filter(c -> !c.isActive() || c.getProfileState() == CompanyProfileState.SUSPENDED).count();
        long totalUsers = userDao.count(new org.springframework.data.mongodb.core.query.Query());
        long totalCustomers = customerDao.count(new org.springframework.data.mongodb.core.query.Query());

        Map<BusinessModule, Long> byModule = new EnumMap<>(BusinessModule.class);
        for (BusinessModule mod : BusinessModule.values()) {
            long count = allCompanies.stream().filter(c -> c.getEnabledModules() != null && c.getEnabledModules().contains(mod)).count();
            byModule.put(mod, count);
        }

        Map<String, Long> byPlan = new HashMap<>();
        for (Company c : allCompanies) {
            String plan = c.getSubscriptionPlan() != null ? c.getSubscriptionPlan().name() : "TRIAL";
            byPlan.put(plan, byPlan.getOrDefault(plan, 0L) + 1);
        }

        BigDecimal revenue = BigDecimal.valueOf(activeTenants * 999L);

        List<CompanyDto> recent = allCompanies.stream()
                .sorted((a, b) -> (b.getCreatedAt() != null && a.getCreatedAt() != null) ? b.getCreatedAt().compareTo(a.getCreatedAt()) : 0)
                .limit(5)
                .map(CompanyDtoMapper::fromCompany)
                .collect(Collectors.toList());

        return SuperAdminDashboardDto.builder()
                .totalTenants(totalTenants)
                .activeTenants(activeTenants)
                .suspendedTenants(suspendedTenants)
                .totalUsers(totalUsers)
                .totalCustomers(totalCustomers)
                .estimatedPlatformRevenue(revenue)
                .tenantsByModule(byModule)
                .tenantsByPlan(byPlan)
                .recentRegistrations(recent)
                .build();
    }

    public PaginatedResponse<CompanyDto> listTenants(String search, int page, int size) {
        validateSuperAdmin();
        List<Company> companies = companyDao.searchCompanies(search, page, size);
        long total = companyDao.countSearchCompanies(search);
        List<CompanyDto> dtos = companies.stream().map(CompanyDtoMapper::fromCompany).collect(Collectors.toList());
        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, total);
    }

    public TenantDetailDto getTenantDetails(String companyId) {
        validateSuperAdmin();
        Company company = companyDao.findById(companyId);
        if (company == null) {
            throw AmcException.notFound("Tenant company not found: " + companyId);
        }

        List<User> users = userDao.findAllByCompanyId(companyId);
        long customerCount = customerDao.countForCompany(companyId);
        long equipmentCount = equipmentDao.countForCompany(companyId);
        long activeAmcCount = amcContractDao.countForCompany(Criteria.where("status").is(ContractStatus.ACTIVE), companyId);

        String planName = "Trial Plan";
        if (company.getSubscriptionPlanId() != null) {
            SubscriptionPlanDefinition planDef = subscriptionPlanDao.findById(company.getSubscriptionPlanId());
            if (planDef != null) {
                planName = planDef.getName();
            }
        } else if (company.getSubscriptionPlan() != null) {
            planName = company.getSubscriptionPlan().name();
        }

        return TenantDetailDto.builder()
                .id(company.get_id())
                .businessName(company.getBusinessName())
                .businessType(company.getBusinessType())
                .ownerName(company.getOwnerName())
                .email(company.getEmail())
                .phone(company.getPhone())
                .address(company.getAddress())
                .city(company.getCity())
                .state(company.getState())
                .pincode(company.getPincode())
                .timezone(company.getTimezone())
                .subscriptionPlan(company.getSubscriptionPlan())
                .subscriptionPlanId(company.getSubscriptionPlanId())
                .subscriptionPlanName(planName)
                .enabledModules(company.getEnabledModules())
                .subscriptionStatus(company.getSubscriptionStatus())
                .trialStartDate(company.getTrialStartDate())
                .trialEndDate(company.getTrialEndDate())
                .active(company.isActive())
                .profileState(company.getProfileState())
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .employeeCount(users.stream().filter(u -> u.getRole() == UserRole.EMPLOYEE).count())
                .customerCount(customerCount)
                .equipmentCount(equipmentCount)
                .activeAmcCount(activeAmcCount)
                .totalOrdersCount(0)
                .users(users.stream().map(UserDtoMapper::fromUser).collect(Collectors.toList()))
                .build();
    }

    public CompanyDto updateTenantStatus(String companyId, CompanyProfileState profileState, Boolean active) {
        validateSuperAdmin();
        User admin = contextFacade.getUser();
        Company company = companyDao.findById(companyId);
        if (company == null) {
            throw AmcException.notFound("Tenant company not found: " + companyId);
        }

        if (profileState != null) {
            company.setProfileState(profileState);
        }
        if (active != null) {
            company.setActive(active);
        }

        company = companyDao.update(company, UserInfoFactory.create(admin));
        log.info("Tenant status updated by Super Admin: id={}, state={}, active={}", companyId, company.getProfileState(), company.isActive());
        return CompanyDtoMapper.fromCompany(company);
    }

    public CompanyDto assignSubscriptionPlan(String companyId, String planId) {
        validateSuperAdmin();
        User admin = contextFacade.getUser();
        Company company = companyDao.findById(companyId);
        if (company == null) {
            throw AmcException.notFound("Tenant company not found: " + companyId);
        }

        SubscriptionPlanDefinition plan = subscriptionPlanDao.findById(planId);
        if (plan == null) {
            plan = subscriptionPlanDao.findByCode(planId);
        }
        if (plan == null) {
            throw AmcException.notFound("Subscription plan definition not found: " + planId);
        }

        company.setSubscriptionPlanId(plan.get_id());
        if (plan.getIncludedModules() != null && !plan.getIncludedModules().isEmpty()) {
            company.setEnabledModules(new HashSet<>(plan.getIncludedModules()));
        }

        company = companyDao.update(company, UserInfoFactory.create(admin));
        log.info("Subscription plan assigned to tenant: companyId={}, planCode={}", companyId, plan.getCode());
        return CompanyDtoMapper.fromCompany(company);
    }

    public CompanyDto updateTenantModules(String companyId, Set<BusinessModule> modules) {
        validateSuperAdmin();
        User admin = contextFacade.getUser();
        Company company = companyDao.findById(companyId);
        if (company == null) {
            throw AmcException.notFound("Tenant company not found: " + companyId);
        }

        company.setEnabledModules(new HashSet<>(modules));
        company = companyDao.update(company, UserInfoFactory.create(admin));
        log.info("Modules updated for tenant: companyId={}, modules={}", companyId, modules);
        return CompanyDtoMapper.fromCompany(company);
    }

    public SubscriptionPlanDto createSubscriptionPlan(CreateSubscriptionPlanRequest request) {
        validateSuperAdmin();
        User admin = contextFacade.getUser();

        if (subscriptionPlanDao.findByCode(request.getCode()) != null) {
            throw AmcException.conflict("Subscription plan already exists with code: " + request.getCode());
        }

        SubscriptionPlanDefinition plan = SubscriptionPlanDefinition.builder()
                .code(request.getCode().trim().toUpperCase())
                .name(request.getName().trim())
                .description(request.getDescription())
                .priceMonthly(request.getPriceMonthly())
                .priceAnnual(request.getPriceAnnual())
                .currency(StringUtils.isNotBlank(request.getCurrency()) ? request.getCurrency() : "INR")
                .includedModules(request.getIncludedModules() != null ? new HashSet<>(request.getIncludedModules()) : Set.of(BusinessModule.SERVICE_AMC))
                .maxEmployees(request.getMaxEmployees() != null ? request.getMaxEmployees() : 10)
                .maxCustomers(request.getMaxCustomers() != null ? request.getMaxCustomers() : 1000)
                .active(true)
                .build();

        plan = subscriptionPlanDao.insert(plan, UserInfoFactory.create(admin));
        return mapToPlanDto(plan);
    }

    public List<SubscriptionPlanDto> listSubscriptionPlans() {
        return subscriptionPlanDao.findAll().stream().map(this::mapToPlanDto).collect(Collectors.toList());
    }

    public SubscriptionPlanDto updateSubscriptionPlan(String id, UpdateSubscriptionPlanRequest request) {
        validateSuperAdmin();
        User admin = contextFacade.getUser();

        SubscriptionPlanDefinition plan = subscriptionPlanDao.findById(id);
        if (plan == null) {
            throw AmcException.notFound("Subscription plan not found: " + id);
        }

        if (request.getName() != null) plan.setName(request.getName().trim());
        if (request.getDescription() != null) plan.setDescription(request.getDescription());
        if (request.getPriceMonthly() != null) plan.setPriceMonthly(request.getPriceMonthly());
        if (request.getPriceAnnual() != null) plan.setPriceAnnual(request.getPriceAnnual());
        if (request.getCurrency() != null) plan.setCurrency(request.getCurrency());
        if (request.getIncludedModules() != null) plan.setIncludedModules(new HashSet<>(request.getIncludedModules()));
        if (request.getMaxEmployees() != null) plan.setMaxEmployees(request.getMaxEmployees());
        if (request.getMaxCustomers() != null) plan.setMaxCustomers(request.getMaxCustomers());
        if (request.getActive() != null) plan.setActive(request.getActive());

        plan = subscriptionPlanDao.update(plan, UserInfoFactory.create(admin));
        return mapToPlanDto(plan);
    }

    private void validateSuperAdmin() {
        User user = contextFacade.getUser();
        if (user == null || user.getRole() != UserRole.SUPER_ADMIN) {
            throw AmcException.forbidden("Platform administrator (SUPER_ADMIN) privileges required");
        }
    }

    private SubscriptionPlanDto mapToPlanDto(SubscriptionPlanDefinition plan) {
        return SubscriptionPlanDto.builder()
                .id(plan.get_id())
                .code(plan.getCode())
                .name(plan.getName())
                .description(plan.getDescription())
                .priceMonthly(plan.getPriceMonthly())
                .priceAnnual(plan.getPriceAnnual())
                .currency(plan.getCurrency())
                .includedModules(plan.getIncludedModules())
                .maxEmployees(plan.getMaxEmployees())
                .maxCustomers(plan.getMaxCustomers())
                .active(plan.isActive())
                .createdAt(plan.getCreatedAt())
                .updatedAt(plan.getUpdatedAt())
                .build();
    }
}
