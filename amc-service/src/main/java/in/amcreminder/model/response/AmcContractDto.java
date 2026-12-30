package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.ContractStatus;
import in.amcreminder.enums.ContractType;
import in.amcreminder.enums.RenewalStatus;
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
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AmcContractDto {
    private String id;
    private String companyId;
    private String amcNumber;
    private String customerId;
    private String customerName;
    private String customerPhone;
    private String equipmentId;
    private String equipmentCategory;
    private String equipmentBrand;
    private String equipmentModel;
    private ContractType contractType;
    private Date startDate;
    private Date endDate;
    private BigDecimal amount;
    private String currency;
    private ContractStatus status;
    private RenewalStatus renewalStatus;
    private int numberOfVisits;
    private int completedVisits;
    private int remainingVisits;
    private String coverageDetails;
    private String exclusions;
    private String previousContractId;
    private String renewedContractId;
    private boolean reminderEnabled;
    private String notes;
    private Date createdAt;
    private Date updatedAt;
}
