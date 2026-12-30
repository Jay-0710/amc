package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.ReminderChannel;
import in.amcreminder.enums.ReminderJobStatus;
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
public class ReminderJobDto {
    private String id;
    private String companyId;
    private String amcContractId;
    private String amcNumber;
    private String customerId;
    private String customerName;
    private String customerPhone;
    private ReminderChannel channel;
    private Date scheduledAt;
    private int offsetDays;
    private ReminderJobStatus status;
    private int attemptCount;
    private Date nextRetryAt;
    private String providerMessageId;
    private String lastError;
    private Date createdAt;
    private Date updatedAt;
}
