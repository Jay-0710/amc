package in.amcreminder.model.entity;

import in.amcreminder.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrderStatusHistory {
    private OrderStatus previousStatus;
    private OrderStatus newStatus;
    private String updatedBy;
    private Date updateTime;
    private String notes;
}
