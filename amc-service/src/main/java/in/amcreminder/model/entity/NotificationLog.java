package in.amcreminder.model.entity;

import in.amcreminder.lib.mongo.model.BaseMongoEntity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "notification_log")
@CompoundIndexes({
        @CompoundIndex(name = "notification_company_job_idx", def = "{'companyId': 1, 'reminderJobId': 1}"),
        @CompoundIndex(name = "notification_company_customer_idx", def = "{'companyId': 1, 'customerId': 1}")
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationLog extends BaseMongoEntity {
    private String companyId;
    private String reminderJobId;
    private String customerId;
    private String recipient;
    private ReminderChannel channel;
    private NotificationProvider provider;

    @Indexed
    private String providerMessageId;

    private String templateCode;

    @Builder.Default
    private NotificationStatus status = NotificationStatus.SUBMITTED;

    private Date sentAt;
    private Date deliveredAt;
    private String failureReason;
}
