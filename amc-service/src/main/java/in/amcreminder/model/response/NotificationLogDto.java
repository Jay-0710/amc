package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.NotificationProvider;
import in.amcreminder.enums.NotificationStatus;
import in.amcreminder.enums.ReminderChannel;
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
public class NotificationLogDto {
    private String id;
    private String companyId;
    private String reminderJobId;
    private String customerId;
    private String recipient;
    private ReminderChannel channel;
    private NotificationProvider provider;
    private String providerMessageId;
    private String templateCode;
    private NotificationStatus status;
    private Date sentAt;
    private Date deliveredAt;
    private String failureReason;
    private Date createdAt;
}
