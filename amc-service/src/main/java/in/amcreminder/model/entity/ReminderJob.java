package in.amcreminder.model.entity;

import in.amcreminder.lib.mongo.model.BaseMongoEntity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.ReminderChannel;
import in.amcreminder.enums.ReminderJobStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "reminder_job")
@CompoundIndexes({
        @CompoundIndex(name = "job_status_scheduled_idx", def = "{'status': 1, 'scheduledAt': 1}"),
        @CompoundIndex(name = "job_company_amc_offset_uidx", def = "{'companyId': 1, 'amcContractId': 1, 'offsetDays': 1}", unique = true),
        @CompoundIndex(name = "job_company_status_idx", def = "{'companyId': 1, 'status': 1}")
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReminderJob extends BaseMongoEntity {
    private String companyId;
    private String amcContractId;
    private String customerId;
    private ReminderChannel channel;
    private Date scheduledAt;
    private int offsetDays;

    @Builder.Default
    private ReminderJobStatus status = ReminderJobStatus.PENDING;

    @Builder.Default
    private int attemptCount = 0;

    private Date nextRetryAt;
    private Date lockedUntil;
    private String providerMessageId;
    private String lastError;
}
