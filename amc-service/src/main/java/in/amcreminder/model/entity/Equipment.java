package in.amcreminder.model.entity;

import in.amcreminder.lib.mongo.model.BaseMongoEntity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.EquipmentCategory;
import in.amcreminder.enums.EquipmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "equipment")
@CompoundIndexes({
        @CompoundIndex(name = "equipment_company_customer_idx", def = "{'companyId': 1, 'customerId': 1}"),
        @CompoundIndex(name = "equipment_company_serial_idx", def = "{'companyId': 1, 'serialNumber': 1}")
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Equipment extends BaseMongoEntity {
    private String companyId;
    private String customerId;
    private EquipmentCategory category;
    private String brand;
    private String model;
    private String serialNumber;
    private Date installationDate;
    private Date warrantyExpiryDate;
    private String location;

    @Builder.Default
    private EquipmentStatus status = EquipmentStatus.ACTIVE;

    private String notes;
}
