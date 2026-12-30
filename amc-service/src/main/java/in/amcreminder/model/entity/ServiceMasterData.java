package in.amcreminder.model.entity;

import in.amcreminder.enums.MasterDataType;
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

@Document(collection = "service_master_data")
@CompoundIndexes({
        @CompoundIndex(name = "master_data_company_type_idx", def = "{'companyId': 1, 'type': 1, 'active': 1}"),
        @CompoundIndex(name = "master_data_company_name_idx", def = "{'companyId': 1, 'type': 1, 'name': 1}")
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceMasterData extends BaseMongoEntity {
    private String companyId;
    private MasterDataType type;
    private String name;
    private String parentCategory;
    private String description;

    @Builder.Default
    private BigDecimal standardCharge = BigDecimal.ZERO;

    @Builder.Default
    private boolean active = true;
}
