package in.amcreminder.model.request;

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
public class UpdateServiceRequest {
    private String serviceType;
    private String issueDescription;
    private ServicePriority servicePriority;
    private ServiceRequestStatus serviceStatus;
    private Date preferredVisitDate;
    private String assignedUserId;
    private BigDecimal estimatedCost;
    private BigDecimal actualCost;
    private String customerNotes;
    private String internalNotes;
    private String resolutionNotes;
}
