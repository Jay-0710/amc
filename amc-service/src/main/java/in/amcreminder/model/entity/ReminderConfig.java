package in.amcreminder.model.entity;

import in.amcreminder.lib.mongo.model.BaseMongoEntity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.ReminderChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "reminder_config")
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReminderConfig extends BaseMongoEntity {

    @Indexed(unique = true)
    private String companyId;

    @Builder.Default
    private boolean enabled = true;

    @Builder.Default
    private ReminderChannel channel = ReminderChannel.WHATSAPP;

    @Builder.Default
    private List<Integer> offsetDays = List.of(30, 15, 7, 1);

    @Builder.Default
    private String sendTime = "09:00";

    @Builder.Default
    private String templateCode = "amc_renewal_reminder_v1";

    @Builder.Default
    private String timezone = "Asia/Kolkata";
}
