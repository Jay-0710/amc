package in.amcreminder.model.entity;

import in.amcreminder.lib.mongo.model.BaseMongoEntity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.FollowUpStatus;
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

@Document(collection = "follow_up")
@CompoundIndexes({
        @CompoundIndex(name = "followup_company_status_next_idx", def = "{'companyId': 1, 'status': 1, 'nextFollowUpAt': 1}"),
        @CompoundIndex(name = "followup_company_amc_idx", def = "{'companyId': 1, 'amcContractId': 1}")
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FollowUp extends BaseMongoEntity {
    private String companyId;
    private String customerId;
    private String amcContractId;

    @Builder.Default
    private FollowUpStatus status = FollowUpStatus.OPEN;

    private Date nextFollowUpAt;
    private String notes;
    private String createdBy;
    private Date completedAt;
}
