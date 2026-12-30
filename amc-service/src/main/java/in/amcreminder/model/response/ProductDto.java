package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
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
public class ProductDto {
    private String id;
    private String companyId;
    private String businessTypeCode;
    private String productName;
    private String productCategory;
    private String description;
    private String unit;
    private BigDecimal sellingPrice;
    private boolean isReturnableAsset;
    private String returnableAssetType;
    private boolean active;
    private Date createdAt;
    private Date updatedAt;
}
