package in.amcreminder.model.request;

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
public class UpdateProductRequest {
    private String productName;
    private String productCategory;
    private String description;
    private String unit;
    private BigDecimal sellingPrice;
    private Boolean active;
}
