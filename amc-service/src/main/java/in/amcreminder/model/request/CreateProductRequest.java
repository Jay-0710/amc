package in.amcreminder.model.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CreateProductRequest {

    @NotBlank(message = "Product name is mandatory")
    private String productName;

    @Builder.Default
    private String businessTypeCode = "LAUNDRY";

    private String productCategory;
    private String description;

    @Builder.Default
    private String unit = "PIECE";

    @NotNull(message = "Selling price is mandatory")
    @DecimalMin(value = "0.0", inclusive = true, message = "Selling price cannot be negative")
    private BigDecimal sellingPrice;

    @Builder.Default
    private boolean isReturnableAsset = false;

    private String returnableAssetType;
}
