package in.amcreminder.model.request;

import in.amcreminder.enums.BusinessModule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CreateSubscriptionPlanRequest {

    @NotBlank(message = "Plan code is mandatory")
    private String code;

    @NotBlank(message = "Plan name is mandatory")
    private String name;

    private String description;

    @NotNull(message = "Monthly price is mandatory")
    private BigDecimal priceMonthly;

    @NotNull(message = "Annual price is mandatory")
    private BigDecimal priceAnnual;

    private String currency;

    private Set<BusinessModule> includedModules;

    private Integer maxEmployees;

    private Integer maxCustomers;
}
