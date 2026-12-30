package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.VisitStatus;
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
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServiceVisitDto {
    private String id;
    private String companyId;
    private String serviceRequestId;
    private String employeeUserId;
    private String employeeName;
    private int visitNumber;
    private Date visitDate;
    private String diagnosis;
    private String workDescription;
    private String actionTaken;
    private List<String> partsUsed;
    private BigDecimal serviceCharge;
    private Date nextServiceDueDate;
    private String customerRemarks;
    private String internalRemarks;
    private VisitStatus visitStatus;
    private Date createdAt;
}
