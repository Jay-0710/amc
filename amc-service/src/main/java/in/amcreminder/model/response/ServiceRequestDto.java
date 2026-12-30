package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.ServicePriority;
import in.amcreminder.enums.ServiceRequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServiceRequestDto {
    private String id;
    private String companyId;
    private String serviceRequestNumber;
    private String customerId;
    private String customerName;
    private String customerPhone;
    private String equipmentId;
    private String equipmentDetails;
    private String serviceType;
    private String issueDescription;
    private ServicePriority servicePriority;
    private Date requestedDate;
    private Date preferredVisitDate;
    private String assignedUserId;
    private String assignedUserName;
    private ServiceRequestStatus serviceStatus;
    private BigDecimal estimatedCost;
    private BigDecimal actualCost;
    private String amcContractId;
    private String customerNotes;
    private String internalNotes;
    private String resolutionNotes;
    private Date completedAt;
    private int visitCount;
    private Date createdAt;
    private Date updatedAt;
}
