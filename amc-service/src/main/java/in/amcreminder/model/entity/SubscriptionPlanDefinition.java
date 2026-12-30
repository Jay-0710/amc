package in.amcreminder.model.entity;

import in.amcreminder.enums.BusinessModule;
import in.amcreminder.lib.mongo.model.BaseMongoEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Document(collection = "subscription_plan")
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionPlanDefinition extends BaseMongoEntity {

    @Indexed(unique = true)
    private String code;

    private String name;
    private String description;

    @Builder.Default
    private BigDecimal priceMonthly = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal priceAnnual = BigDecimal.ZERO;

    @Builder.Default
    private String currency = "INR";

    @Builder.Default
    private Set<BusinessModule> includedModules = new HashSet<>(Set.of(BusinessModule.SERVICE_AMC));

    @Builder.Default
    private int maxEmployees = 10;

    @Builder.Default
    private int maxCustomers = 1000;

    @Builder.Default
    private boolean active = true;
}
