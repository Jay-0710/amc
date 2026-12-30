package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.FulfillmentMode;
import in.amcreminder.enums.OrderStatus;
import in.amcreminder.enums.OrderType;
import in.amcreminder.enums.PaymentMethod;
import in.amcreminder.enums.PaymentStatus;
import in.amcreminder.model.entity.OrderItem;
import in.amcreminder.model.entity.OrderStatusHistory;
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
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderDto {
    private String id;
    private String companyId;
    private String orderNumber;
    private String businessTypeCode;
    private String customerId;
    private String customerName;
    private String customerPhone;
    private OrderType orderType;
    private Date orderDate;
    private List<OrderItem> orderItems;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal tax;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal pendingAmount;
    private PaymentStatus paymentStatus;
    private OrderStatus orderStatus;
    private FulfillmentMode fulfillmentMode;
    private List<OrderStatusHistory> statusHistory;
    private PaymentMethod paymentMethod;
    private String paymentReference;
    private Date readyAt;
    private Date deliveredAt;
    private String notes;
    private Date createdAt;
    private Date updatedAt;
}
