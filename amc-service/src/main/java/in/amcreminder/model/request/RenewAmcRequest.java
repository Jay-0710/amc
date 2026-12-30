package in.amcreminder.model.request;

import in.amcreminder.enums.ContractType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class RenewAmcRequest {

    @NotNull(message = "New start date is required")
    private Date startDate;

    @NotNull(message = "New end date is required")
    private Date endDate;

    @NotNull(message = "New contract amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than zero")
    private BigDecimal amount;

    private ContractType contractType;
    private String notes;
}
