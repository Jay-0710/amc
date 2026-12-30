package in.amcreminder.model.request;

import in.amcreminder.enums.BusinessModule;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSubscriptionPlanRequest {
    private String name;
    private String description;
    private BigDecimal priceMonthly;
    private BigDecimal priceAnnual;
    private String currency;
    private Set<BusinessModule> includedModules;
    private Integer maxEmployees;
    private Integer maxCustomers;
    private Boolean active;
}
