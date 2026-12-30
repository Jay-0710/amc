package in.amcreminder.service;

import in.amcreminder.enums.BusinessModule;
import in.amcreminder.enums.BusinessType;
import in.amcreminder.enums.CompanyProfileState;
import in.amcreminder.enums.ReminderChannel;
import in.amcreminder.enums.SubscriptionPlan;
import in.amcreminder.enums.SubscriptionStatus;
import in.amcreminder.enums.UserProfileState;
import in.amcreminder.enums.UserRole;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.Company;
import in.amcreminder.model.entity.ReminderConfig;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.RegisterBusinessRequest;
import in.amcreminder.model.response.AuthResponse;
import in.amcreminder.repository.CompanyDao;
import in.amcreminder.repository.ReminderConfigDao;
import in.amcreminder.repository.UserDao;
import in.amcreminder.util.CompanyDtoMapper;
import in.amcreminder.util.UserDtoMapper;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final CompanyDao companyDao;
    private final UserDao userDao;
    private final ReminderConfigDao reminderConfigDao;
    private final BCryptPasswordEncoder passwordEncoder;
    private final IAmcRequestContextFacade contextFacade;

    public AuthResponse registerBusiness(RegisterBusinessRequest request) {
        log.info("Registering new business: email={}, businessName={}", request.getEmail(), request.getBusinessName());

        if (companyDao.existsByEmail(request.getEmail()) || userDao.existsByEmail(request.getEmail())) {
            throw AmcException.conflict("Account already exists with email: " + request.getEmail());
        }

        Date now = new Date();
        Date trialEnd = Date.from(Instant.now().plus(14, ChronoUnit.DAYS));

        // 1. Create Company with initial SERVICE_AMC entitlement
        Set<BusinessModule> defaultModules = new HashSet<>(Set.of(BusinessModule.SERVICE_AMC));

        Company company = Company.builder()
                .businessName(request.getBusinessName().trim())
                .businessType(request.getBusinessType())
                .ownerName(request.getOwnerName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .phone(request.getPhone().trim())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .timezone(request.getTimezone() != null ? request.getTimezone() : "Asia/Kolkata")
                .subscriptionPlan(SubscriptionPlan.TRIAL)
                .subscriptionStatus(SubscriptionStatus.TRIALING)
                .enabledModules(defaultModules)
                .trialStartDate(now)
                .trialEndDate(trialEnd)
                .active(true)
                .profileState(CompanyProfileState.ACTIVE)
                .build();

        UserInfo systemInfo = new UserInfo("system", "system", "System");
        company = companyDao.insert(company, systemInfo);

        // 2. Create Admin User (ADMIN role)
        User user = User.builder()
                .companyId(company.get_id())
                .email(request.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getOwnerName().trim())
                .phone(request.getPhone().trim())
                .role(UserRole.ADMIN)
                .profileState(UserProfileState.ACTIVE)
                .active(true)
                .build();

        user = userDao.insert(user, systemInfo);

        // 3. Create Default Reminder Configuration for the Company
        ReminderConfig reminderConfig = ReminderConfig.builder()
                .companyId(company.get_id())
                .enabled(true)
                .channel(ReminderChannel.WHATSAPP)
                .offsetDays(List.of(30, 15, 7, 1))
                .sendTime("09:00")
                .templateCode("amc_renewal_reminder_v1")
                .timezone(company.getTimezone())
                .build();

        reminderConfigDao.insert(reminderConfig, UserInfoFactory.create(user));

        log.info("Business registered successfully. companyId={}, userId={}", company.get_id(), user.get_id());

        return AuthResponse.builder()
                .user(UserDtoMapper.fromUser(user))
                .company(CompanyDtoMapper.fromCompany(company))
                .message("Business registration successful. Please log in.")
                .build();
    }

    public AuthResponse getCurrentUser() {
        User user = contextFacade.getUser();
        if (user == null) {
            throw AmcException.unauthorized("No authenticated user session found");
        }

        if (user.getRole() == UserRole.SUPER_ADMIN) {
            return AuthResponse.builder()
                    .user(UserDtoMapper.fromUser(user))
                    .company(null)
                    .message("Super Admin session active")
                    .build();
        }

        Company company = contextFacade.getCompany();
        if (company == null && user.getCompanyId() != null) {
            company = companyDao.findById(user.getCompanyId());
        }

        if (company == null) {
            throw AmcException.unauthorized("No authenticated company found for session");
        }

        return AuthResponse.builder()
                .user(UserDtoMapper.fromUser(user))
                .company(CompanyDtoMapper.fromCompany(company))
                .message("Session active")
                .build();
    }
}
