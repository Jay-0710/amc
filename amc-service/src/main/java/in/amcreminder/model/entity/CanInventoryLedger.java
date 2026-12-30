package in.amcreminder.model.entity;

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

@Document(collection = "can_inventory_ledger")
@CompoundIndexes({
        @CompoundIndex(name = "can_ledger_company_customer_idx", def = "{'companyId': 1, 'customerId': 1, 'transactionDate': -1}")
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CanInventoryLedger extends BaseMongoEntity {
    private String companyId;
    private String customerId;
    private String deliveryOrderId;
    private int cansDelivered;
    private int cansCollected;
    private int currentHolding;
    private Date transactionDate;
    private String notes;
}
