package in.amcreminder.model.entity;

import in.amcreminder.lib.mongo.model.BaseMongoEntity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.Date;

@Document(collection = "amc_contract")
@CompoundIndexes({
        @CompoundIndex(name = "amc_company_status_enddate_idx", def = "{'companyId': 1, 'status': 1, 'endDate': 1}"),
        @CompoundIndex(name = "amc_company_customer_idx", def = "{'companyId': 1, 'customerId': 1}"),
        @CompoundIndex(name = "amc_company_equipment_idx", def = "{'companyId': 1, 'equipmentId': 1}"),
        @CompoundIndex(name = "amc_company_amcnumber_uidx", def = "{'companyId': 1, 'amcNumber': 1}", unique = true)
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AmcContract extends BaseMongoEntity {
    private String companyId;
    private String amcNumber;
    private String customerId;
    private String equipmentId;
    private ContractType contractType;
    private Date startDate;
    private Date endDate;
    private BigDecimal amount;

    @Builder.Default
    private String currency = "INR";

    @Builder.Default
    private ContractStatus status = ContractStatus.ACTIVE;

    @Builder.Default
    private RenewalStatus renewalStatus = RenewalStatus.NOT_CONTACTED;

    @Builder.Default
    private int numberOfVisits = 4;

    @Builder.Default
    private int completedVisits = 0;

    @Builder.Default
    private int remainingVisits = 4;

    private String coverageDetails;
    private String exclusions;

    private String previousContractId;
    private String renewedContractId;

    @Builder.Default
    private boolean reminderEnabled = true;

    private String notes;
}
