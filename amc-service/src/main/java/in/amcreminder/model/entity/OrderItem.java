package in.amcreminder.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrderItem {
    private String productId;
    private String productName;
    private String itemName; // for backward compatibility
    private String description;
    private int quantity;

    @Builder.Default
    private String unit = "PIECE";

    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String notes;

    // Helper to ensure itemName always reflects productName
    public String getItemName() {
        return itemName != null ? itemName : productName;
    }

    public String getProductName() {
        return productName != null ? productName : itemName;
    }
}
