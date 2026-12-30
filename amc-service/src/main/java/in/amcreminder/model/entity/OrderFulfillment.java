package in.amcreminder.model.entity;

import in.amcreminder.enums.FulfillmentMode;
import in.amcreminder.enums.FulfillmentStatus;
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

import java.math.BigDecimal;
import java.util.Date;

@Document(collection = "order_fulfillments")
@CompoundIndexes({
        @CompoundIndex(name = "fulfillment_company_date_idx", def = "{'companyId': 1, 'scheduledDate': 1, 'status': 1}"),
        @CompoundIndex(name = "fulfillment_company_order_idx", def = "{'companyId': 1, 'orderId': 1}"),
        @CompoundIndex(name = "fulfillment_company_customer_idx", def = "{'companyId': 1, 'customerId': 1}"),
        @CompoundIndex(name = "fulfillment_company_assigned_idx", def = "{'companyId': 1, 'assignedUserId': 1, 'scheduledDate': 1}")
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderFulfillment extends BaseMongoEntity {
    private String companyId;
    private String orderId;
    private String orderNumber;
    private String subscriptionId;
    private String customerId;

    @Builder.Default
    private String businessTypeCode = "DELIVERY";

    @Builder.Default
    private FulfillmentMode fulfillmentMode = FulfillmentMode.DELIVERY;

    private String assignedUserId;
    private Date scheduledDate;

    @Builder.Default
    private FulfillmentStatus status = FulfillmentStatus.SCHEDULED;

    private String deliveryAddress;
    private Date completedDate;

    @Builder.Default
    private BigDecimal deliveredQuantity = BigDecimal.ONE;

    @Builder.Default
    private int returnableItemsCollected = 0;

    private String failureReason;
    private String notes;
}
