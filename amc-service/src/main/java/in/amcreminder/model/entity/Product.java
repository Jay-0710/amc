package in.amcreminder.model.entity;

import in.amcreminder.lib.mongo.model.BaseMongoEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Document(collection = "product")
@CompoundIndexes({
        @CompoundIndex(name = "product_company_category_idx", def = "{'companyId': 1, 'productCategory': 1, 'active': 1}"),
        @CompoundIndex(name = "product_company_business_type_idx", def = "{'companyId': 1, 'businessTypeCode': 1, 'active': 1}"),
        @CompoundIndex(name = "product_company_name_idx", def = "{'companyId': 1, 'productName': 1}")
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product extends BaseMongoEntity {
    private String companyId;

    @Builder.Default
    private String businessTypeCode = "LAUNDRY";

    private String productName;
    private String productCategory;
    private String description;

    @Builder.Default
    private String unit = "PIECE";

    @Builder.Default
    private BigDecimal sellingPrice = BigDecimal.ZERO;

    @Builder.Default
    private boolean isReturnableAsset = false;

    private String returnableAssetType;

    @Builder.Default
    private boolean active = true;
}
