package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.FollowUpStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FollowUpDto {
    private String id;
    private String companyId;
    private String customerId;
    private String customerName;
    private String customerPhone;
    private String amcContractId;
    private String amcNumber;
    private FollowUpStatus status;
    private Date nextFollowUpAt;
    private String notes;
    private String createdBy;
    private Date completedAt;
    private Date createdAt;
    private Date updatedAt;
}
