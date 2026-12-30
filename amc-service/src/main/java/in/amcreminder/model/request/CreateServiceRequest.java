package in.amcreminder.model.request;

import in.amcreminder.enums.ServicePriority;
import jakarta.validation.constraints.NotBlank;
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
public class CreateServiceRequest {

    @NotBlank(message = "Customer ID is required")
    private String customerId;

    @NotBlank(message = "Equipment ID is required")
    private String equipmentId;

    @NotBlank(message = "Service type is required")
    private String serviceType;

    @NotBlank(message = "Issue description is required")
    private String issueDescription;

    @Builder.Default
    private ServicePriority servicePriority = ServicePriority.MEDIUM;

    private Date preferredVisitDate;
    private String assignedUserId;
    private BigDecimal estimatedCost;
    private String amcContractId;
    private String customerNotes;
    private String internalNotes;
}
