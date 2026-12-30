package in.amcreminder.util;

import in.amcreminder.model.entity.Company;
import in.amcreminder.model.response.CompanyDto;

public class CompanyDtoMapper {

    public static CompanyDto fromCompany(Company company) {
        if (company == null) return null;
        return CompanyDto.builder()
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
                .enabledModules(company.getEnabledModules())
                .subscriptionStatus(company.getSubscriptionStatus())
                .trialStartDate(company.getTrialStartDate())
                .trialEndDate(company.getTrialEndDate())
                .active(company.isActive())
                .profileState(company.getProfileState())
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .build();
    }
}
