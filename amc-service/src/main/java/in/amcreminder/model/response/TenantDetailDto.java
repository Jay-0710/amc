package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.BusinessModule;
import in.amcreminder.enums.BusinessType;
import in.amcreminder.enums.CompanyProfileState;
import in.amcreminder.enums.SubscriptionPlan;
import in.amcreminder.enums.SubscriptionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TenantDetailDto {
    private String id;
    private String businessName;
    private BusinessType businessType;
    private String ownerName;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String timezone;
    private SubscriptionPlan subscriptionPlan;
    private String subscriptionPlanId;
    private String subscriptionPlanName;
    private Set<BusinessModule> enabledModules;
    private SubscriptionStatus subscriptionStatus;
    private Date trialStartDate;
    private Date trialEndDate;
    private boolean active;
    private CompanyProfileState profileState;
    private Date createdAt;
    private Date updatedAt;

    // Metrics
    private long employeeCount;
    private long customerCount;
    private long equipmentCount;
    private long activeAmcCount;
    private long totalOrdersCount;

    // Users
    private List<UserDto> users;
}
