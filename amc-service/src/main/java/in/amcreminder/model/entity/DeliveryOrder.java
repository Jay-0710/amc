package in.amcreminder.model.entity;

import in.amcreminder.enums.DeliveryStatus;
import in.amcreminder.enums.PaymentMethod;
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

@Document(collection = "delivery_order")
@CompoundIndexes({
        @CompoundIndex(name = "delivery_unique_sub_date_uidx", def = "{'companyId': 1, 'subscriptionId': 1, 'deliveryDate': 1}", unique = true, sparse = true),
        @CompoundIndex(name = "delivery_company_date_status_idx", def = "{'companyId': 1, 'deliveryDate': 1, 'deliveryStatus': 1}"),
        @CompoundIndex(name = "delivery_company_assigned_idx", def = "{'companyId': 1, 'assignedUserId': 1, 'deliveryDate': 1}"),
        @CompoundIndex(name = "delivery_company_number_uidx", def = "{'companyId': 1, 'deliveryOrderNumber': 1}", unique = true)
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryOrder extends BaseMongoEntity {
    private String companyId;
    private String deliveryOrderNumber;
    private String subscriptionId;
    private String deliveryDate; // YYYY-MM-DD
    private String customerId;
    private String customerName;
    private String customerPhone;
    private String deliveryAddress;
    private String productId;
    private String productName;

    @Builder.Default
    private int plannedQuantity = 1;

    @Builder.Default
    private int deliveredQuantity = 0;

    @Builder.Default
    private int emptyCansReturned = 0;

    @Builder.Default
    private BigDecimal unitPrice = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal paymentCollected = BigDecimal.ZERO;

    private PaymentMethod paymentMethod;

    @Builder.Default
    private DeliveryStatus deliveryStatus = DeliveryStatus.PENDING;

    private String assignedUserId;
    private String assignedUserName;
    private String failureReason;
    private String deliveryNotes;
    private Date completedAt;
}
