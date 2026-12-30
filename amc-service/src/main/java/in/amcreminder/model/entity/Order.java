package in.amcreminder.model.entity;

import in.amcreminder.enums.FulfillmentMode;
import in.amcreminder.enums.OrderStatus;
import in.amcreminder.enums.OrderType;
import in.amcreminder.enums.PaymentMethod;
import in.amcreminder.enums.PaymentStatus;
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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Document(collection = "customer_order")
@CompoundIndexes({
        @CompoundIndex(name = "order_company_status_idx", def = "{'companyId': 1, 'orderStatus': 1, 'orderDate': -1}"),
        @CompoundIndex(name = "order_company_customer_idx", def = "{'companyId': 1, 'customerId': 1}"),
        @CompoundIndex(name = "order_company_btype_idx", def = "{'companyId': 1, 'businessTypeCode': 1, 'orderDate': -1}"),
        @CompoundIndex(name = "order_company_number_uidx", def = "{'companyId': 1, 'orderNumber': 1}", unique = true)
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order extends BaseMongoEntity {
    private String companyId;
    private String orderNumber;

    @Builder.Default
    private String businessTypeCode = "LAUNDRY";

    private String customerId;

    @Builder.Default
    private OrderType orderType = OrderType.LAUNDRY;

    private Date orderDate;

    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    @Builder.Default
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal discount = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal tax = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal pendingAmount = BigDecimal.ZERO;

    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    @Builder.Default
    private OrderStatus orderStatus = OrderStatus.CREATED;

    @Builder.Default
    private FulfillmentMode fulfillmentMode = FulfillmentMode.CUSTOMER_COLLECTION;

    @Builder.Default
    private List<OrderStatusHistory> statusHistory = new ArrayList<>();

    private PaymentMethod paymentMethod;
    private String paymentReference;

    private Date readyAt;
    private Date deliveredAt;
    private String notes;

    // Helper compatibility method
    public BigDecimal getTaxAmount() {
        return tax;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.tax = taxAmount;
    }
}
