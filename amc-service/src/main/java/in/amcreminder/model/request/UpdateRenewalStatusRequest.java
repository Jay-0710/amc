package in.amcreminder.model.request;

import in.amcreminder.enums.RenewalStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UpdateRenewalStatusRequest {

    @NotNull(message = "Renewal status is required")
    private RenewalStatus renewalStatus;

    private String notes;
}
