package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.ReminderChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReminderConfigDto {
    private String id;
    private String companyId;
    private boolean enabled;
    private ReminderChannel channel;
    private List<Integer> offsetDays;
    private String sendTime;
    private String templateCode;
    private String timezone;
    private Date createdAt;
    private Date updatedAt;
}
