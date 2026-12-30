package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.BusinessModule;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubscriptionPlanDto {
    private String id;
    private String code;
    private String name;
    private String description;
    private BigDecimal priceMonthly;
    private BigDecimal priceAnnual;
    private String currency;
    private Set<BusinessModule> includedModules;
    private int maxEmployees;
    private int maxCustomers;
    private boolean active;
    private Date createdAt;
    private Date updatedAt;
}
