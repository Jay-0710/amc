package in.amcreminder.model.entity;

import in.amcreminder.enums.ServicePriority;
import in.amcreminder.enums.ServiceRequestStatus;
import in.amcreminder.lib.mongo.model.BaseMongoEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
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

@Document(collection = "service_request")
@CompoundIndexes({
        @CompoundIndex(name = "sr_company_status_idx", def = "{'companyId': 1, 'serviceStatus': 1}"),
        @CompoundIndex(name = "sr_company_customer_idx", def = "{'companyId': 1, 'customerId': 1}"),
        @CompoundIndex(name = "sr_company_equipment_idx", def = "{'companyId': 1, 'equipmentId': 1}"),
        @CompoundIndex(name = "sr_company_assigned_idx", def = "{'companyId': 1, 'assignedUserId': 1, 'serviceStatus': 1}"),
        @CompoundIndex(name = "sr_company_number_uidx", def = "{'companyId': 1, 'serviceRequestNumber': 1}", unique = true)
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceRequest extends BaseMongoEntity {
    private String companyId;
    private String serviceRequestNumber;
    private String customerId;
    private String equipmentId;
    private String serviceType;
    private String issueDescription;

    @Builder.Default
    private ServicePriority servicePriority = ServicePriority.MEDIUM;

    private Date requestedDate;
    private Date preferredVisitDate;
    private String assignedUserId;
    private String assignedUserName;

    @Builder.Default
    private ServiceRequestStatus serviceStatus = ServiceRequestStatus.OPEN;

    @Builder.Default
    private BigDecimal estimatedCost = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal actualCost = BigDecimal.ZERO;

    private String amcContractId;
    private String customerNotes;
    private String internalNotes;
    private String resolutionNotes;
    private Date completedAt;

    @Builder.Default
    private int visitCount = 0;
}
