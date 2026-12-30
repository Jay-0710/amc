package in.amcreminder.model.request;

import in.amcreminder.enums.ReminderChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UpdateReminderConfigRequest {
    private Boolean enabled;
    private ReminderChannel channel;
    private List<Integer> offsetDays;
    private String sendTime;
    private String templateCode;
    private String timezone;
}
