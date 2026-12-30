package in.amcreminder.model.request;

import in.amcreminder.enums.BusinessModule;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTenantModuleRequest {
    @NotEmpty(message = "At least one module must be specified")
    private Set<BusinessModule> modules;
}
