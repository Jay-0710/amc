package in.amcreminder.model.entity;

import in.amcreminder.enums.ReturnableTransactionType;
import in.amcreminder.lib.mongo.model.BaseMongoEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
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

@Document(collection = "returnable_item_ledger")
@CompoundIndexes({
        @CompoundIndex(name = "returnable_company_customer_idx", def = "{'companyId': 1, 'customerId': 1, 'transactionDate': -1}"),
        @CompoundIndex(name = "returnable_company_asset_idx", def = "{'companyId': 1, 'assetType': 1}")
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReturnableItemLedger extends BaseMongoEntity {
    private String companyId;
    private String customerId;
    private String orderId;
    private String fulfillmentId;

    @Builder.Default
    private String assetType = "20L_WATER_CAN";

    private Date transactionDate;

    @Builder.Default
    private ReturnableTransactionType transactionType = ReturnableTransactionType.ISSUED;

    @Builder.Default
    private int quantityIssued = 0;

    @Builder.Default
    private int quantityReturned = 0;

    @Builder.Default
    private int runningBalance = 0;

    private String notes;
    private String recordedBy;
}
