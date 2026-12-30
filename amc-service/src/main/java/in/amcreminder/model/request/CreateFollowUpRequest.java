package in.amcreminder.model.request;

import jakarta.validation.constraints.NotBlank;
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
public class CreateFollowUpRequest {

    @NotBlank(message = "Customer ID is required")
    private String customerId;

    @NotBlank(message = "AMC Contract ID is required")
    private String amcContractId;

    private Date nextFollowUpAt;
    private String notes;
}
