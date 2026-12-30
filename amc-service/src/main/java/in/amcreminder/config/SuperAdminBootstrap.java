package in.amcreminder.config;

import in.amcreminder.enums.BusinessModule;
import in.amcreminder.enums.UserProfileState;
import in.amcreminder.enums.UserRole;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.SubscriptionPlanDefinition;
import in.amcreminder.model.entity.User;
import in.amcreminder.repository.SubscriptionPlanDao;
import in.amcreminder.repository.UserDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class SuperAdminBootstrap {

    private final UserDao userDao;
    private final SubscriptionPlanDao subscriptionPlanDao;
    private final BCryptPasswordEncoder passwordEncoder;

    @EventListener(ApplicationReadyEvent.class)
    public void seedInitialData() {
        seedSuperAdmin();
        seedSubscriptionPlans();
    }

    private void seedSuperAdmin() {
        long count = userDao.count(Criteria.where("role").is(UserRole.SUPER_ADMIN));
        if (count == 0) {
            String defaultEmail = "superadmin@localbiz.io";
            if (!userDao.existsByEmail(defaultEmail)) {
                log.info("Bootstrapping initial Super Admin: {}", defaultEmail);
                UserInfo system = new UserInfo("system", "system", "System Bootstrap");
                User superAdmin = User.builder()
                        .email(defaultEmail)
                        .password(passwordEncoder.encode("SuperAdmin123!"))
                        .firstName("Platform")
                        .lastName("SuperAdmin")
                        .phone("9999999999")
                        .role(UserRole.SUPER_ADMIN)
                        .profileState(UserProfileState.ACTIVE)
                        .active(true)
                        .build();
                userDao.insert(superAdmin, system);
                log.info("Super Admin bootstrap completed successfully.");
            }
        }
    }

    private void seedSubscriptionPlans() {
        if (subscriptionPlanDao.findByCode("SERVICE_PRO") == null) {
            UserInfo system = new UserInfo("system", "system", "System Bootstrap");
            SubscriptionPlanDefinition servicePlan = SubscriptionPlanDefinition.builder()
                    .code("SERVICE_PRO")
                    .name("Service & AMC Professional")
                    .description("Full equipment lifecycle, service tickets, technician visits & AMC reminder engine")
                    .priceMonthly(BigDecimal.valueOf(999))
                    .priceAnnual(BigDecimal.valueOf(9990))
                    .currency("INR")
                    .includedModules(Set.of(BusinessModule.SERVICE_AMC))
                    .maxEmployees(15)
                    .maxCustomers(2000)
                    .active(true)
                    .build();
            subscriptionPlanDao.insert(servicePlan, system);
        }

        if (subscriptionPlanDao.findByCode("ORDER_DELIVERY_PRO") == null) {
            UserInfo system = new UserInfo("system", "system", "System Bootstrap");
            SubscriptionPlanDefinition orderPlan = SubscriptionPlanDefinition.builder()
                    .code("ORDER_DELIVERY_PRO")
                    .name("Order & Delivery Professional")
                    .description("Walk-in laundry billing, 20L water can subscriptions & empty can tracking")
                    .priceMonthly(BigDecimal.valueOf(999))
                    .priceAnnual(BigDecimal.valueOf(9990))
                    .currency("INR")
                    .includedModules(Set.of(BusinessModule.ORDER_DELIVERY))
                    .maxEmployees(15)
                    .maxCustomers(2000)
                    .active(true)
                    .build();
            subscriptionPlanDao.insert(orderPlan, system);
        }

        if (subscriptionPlanDao.findByCode("LOCALBIZ_ALL_IN_ONE") == null) {
            UserInfo system = new UserInfo("system", "system", "System Bootstrap");
            SubscriptionPlanDefinition allInOne = SubscriptionPlanDefinition.builder()
                    .code("LOCALBIZ_ALL_IN_ONE")
                    .name("LocalBiz All-in-One Enterprise")
                    .description("Comprehensive access to both Service & AMC and Order & Delivery business engines")
                    .priceMonthly(BigDecimal.valueOf(1499))
                    .priceAnnual(BigDecimal.valueOf(14990))
                    .currency("INR")
                    .includedModules(Set.of(BusinessModule.SERVICE_AMC, BusinessModule.ORDER_DELIVERY))
                    .maxEmployees(50)
                    .maxCustomers(10000)
                    .active(true)
                    .build();
            subscriptionPlanDao.insert(allInOne, system);
        }
    }
}
