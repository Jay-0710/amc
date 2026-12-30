package in.amcreminder.model.request;

import in.amcreminder.enums.FulfillmentMode;
import in.amcreminder.enums.OrderType;
import in.amcreminder.enums.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

    @NotBlank(message = "Customer ID is required")
    private String customerId;

    @Builder.Default
    private String businessTypeCode = "LAUNDRY";

    @Builder.Default
    private OrderType orderType = OrderType.LAUNDRY;

    @Builder.Default
    private FulfillmentMode fulfillmentMode = FulfillmentMode.CUSTOMER_COLLECTION;

    private Date orderDate;

    @NotEmpty(message = "Order must have at least one item")
    @Valid
    private List<OrderItemRequest> items;

    private BigDecimal discount;
    private BigDecimal tax;

    private BigDecimal paidAmount;
    private PaymentMethod paymentMethod;
    private String paymentReference;

    private String deliveryAddress;
    private String assignedUserId;

    private String notes;
}
