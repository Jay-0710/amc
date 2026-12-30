package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.DeliveryFrequency;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WaterSubscriptionDto {
    private String id;
    private String companyId;
    private String subscriptionNumber;
    private String customerId;
    private String customerName;
    private String customerPhone;
    private String productId;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
    private DeliveryFrequency frequency;
    private Set<String> selectedDays;
    private Date startDate;
    private Date endDate;
    private String subscriptionStatus;
    private String deliveryAddress;
    private String assignedUserId;
    private String assignedUserName;
    private String notes;
    private boolean active;
    private Date createdAt;
    private Date updatedAt;
}
