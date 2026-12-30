package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.DeliveryStatus;
import in.amcreminder.enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeliveryOrderDto {
    private String id;
    private String companyId;
    private String deliveryOrderNumber;
    private String subscriptionId;
    private String deliveryDate;
    private String customerId;
    private String customerName;
    private String customerPhone;
    private String deliveryAddress;
    private String productId;
    private String productName;
    private int plannedQuantity;
    private int deliveredQuantity;
    private int emptyCansReturned;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private BigDecimal paymentCollected;
    private PaymentMethod paymentMethod;
    private DeliveryStatus deliveryStatus;
    private String assignedUserId;
    private String assignedUserName;
    private String failureReason;
    private String deliveryNotes;
    private Date completedAt;
    private Date createdAt;
}
