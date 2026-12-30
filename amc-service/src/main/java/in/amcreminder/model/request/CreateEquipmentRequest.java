package in.amcreminder.model.request;

import in.amcreminder.enums.EquipmentCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CreateEquipmentRequest {

    @NotBlank(message = "Customer ID is required")
    private String customerId;

    @NotNull(message = "Equipment category is required")
    private EquipmentCategory category;

    private String brand;
    private String model;
    private String serialNumber;
    private Date installationDate;
    private Date warrantyExpiryDate;
    private String location;
    private String notes;
}
