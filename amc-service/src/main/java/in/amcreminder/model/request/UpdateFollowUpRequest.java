package in.amcreminder.model.request;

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
public class UpdateFollowUpRequest {
    private FollowUpStatus status;
    private Date nextFollowUpAt;
    private String notes;
}
