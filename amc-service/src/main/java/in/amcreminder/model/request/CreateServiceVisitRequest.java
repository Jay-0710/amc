package in.amcreminder.model.request;

import in.amcreminder.enums.VisitStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateServiceVisitRequest {

    @NotBlank(message = "Service request ID is required")
    private String serviceRequestId;

    private String employeeUserId;

    private Date visitDate;
    private String diagnosis;
    private String workDescription;
    private String actionTaken;
    private List<String> partsUsed;
    private BigDecimal serviceCharge;
    private Date nextServiceDueDate;
    private String customerRemarks;
    private String internalRemarks;

    @Builder.Default
    private VisitStatus visitStatus = VisitStatus.COMPLETED;
}
