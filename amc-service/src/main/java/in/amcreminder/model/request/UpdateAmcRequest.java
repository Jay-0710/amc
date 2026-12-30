package in.amcreminder.model.request;

import in.amcreminder.enums.ContractType;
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
public class UpdateAmcRequest {
    private ContractType contractType;
    private Date startDate;
    private Date endDate;
    private BigDecimal amount;
    private String currency;
    private Integer numberOfVisits;
    private Integer completedVisits;
    private String coverageDetails;
    private String exclusions;
    private Boolean reminderEnabled;
    private String notes;
}
