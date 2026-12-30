package in.amcreminder.model.request;

import in.amcreminder.enums.MasterDataType;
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
public class CreateServiceMasterDataRequest {

    @NotNull(message = "Type is mandatory")
    private MasterDataType type;

    @NotBlank(message = "Name is mandatory")
    private String name;

    private String parentCategory;
    private String description;
    private BigDecimal standardCharge;
}
