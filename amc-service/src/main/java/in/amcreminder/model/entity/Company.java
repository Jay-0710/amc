package in.amcreminder.model.entity;

import in.amcreminder.lib.mongo.model.BaseMongoEntity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
import lombok.ToString;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Document(collection = "company")
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company extends BaseMongoEntity {
    private String businessName;
    private BusinessType businessType;
    private String ownerName;

    @Indexed(unique = true)
    private String email;

    @Indexed
    private String phone;

    private String address;
    private String city;
    private String state;
    private String pincode;

    @Builder.Default
    private String timezone = "Asia/Kolkata";

    @Builder.Default
    private SubscriptionPlan subscriptionPlan = SubscriptionPlan.TRIAL;

    private String subscriptionPlanId;

    @Builder.Default
    private Set<BusinessModule> enabledModules = new HashSet<>(Set.of(BusinessModule.SERVICE_AMC));

    @Builder.Default
    private SubscriptionStatus subscriptionStatus = SubscriptionStatus.TRIALING;

    private Date trialStartDate;
    private Date trialEndDate;

    @Builder.Default
    private boolean active = true;

    @Builder.Default
    private CompanyProfileState profileState = CompanyProfileState.ACTIVE;

    public boolean isModuleEnabled(BusinessModule module) {
        return enabledModules != null && enabledModules.contains(module);
    }
}
