package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.EquipmentCategory;
import in.amcreminder.enums.EquipmentStatus;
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
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EquipmentDto {
    private String id;
    private String companyId;
    private String customerId;
    private String customerName;
    private EquipmentCategory category;
    private String brand;
    private String model;
    private String serialNumber;
    private Date installationDate;
    private Date warrantyExpiryDate;
    private String location;
    private EquipmentStatus status;
    private String notes;
    private Date createdAt;
    private Date updatedAt;
}
