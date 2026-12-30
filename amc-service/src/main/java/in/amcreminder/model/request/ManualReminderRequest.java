package in.amcreminder.model.request;

import in.amcreminder.enums.ReminderChannel;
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
public class ManualReminderRequest {
    private ReminderChannel channel;
    private String customMessage;
}
