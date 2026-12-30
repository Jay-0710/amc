package in.amcreminder.model.response;

import in.amcreminder.enums.MasterDataType;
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
public class ServiceMasterDataDto {
    private String id;
    private String companyId;
    private MasterDataType type;
    private String name;
    private String parentCategory;
    private String description;
    private BigDecimal standardCharge;
    private boolean active;
    private Date createdAt;
}
