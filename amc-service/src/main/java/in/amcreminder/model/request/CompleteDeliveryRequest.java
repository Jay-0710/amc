package in.amcreminder.model.request;

import in.amcreminder.enums.DeliveryStatus;
import in.amcreminder.enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompleteDeliveryRequest {
    private int deliveredQuantity;
    private int emptyCansReturned;
    private BigDecimal paymentCollected;
    private PaymentMethod paymentMethod;
    private DeliveryStatus deliveryStatus;
    private String failureReason;
    private String notes;
}
