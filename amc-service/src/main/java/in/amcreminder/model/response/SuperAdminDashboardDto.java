package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.BusinessModule;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SuperAdminDashboardDto {
    private long totalTenants;
    private long activeTenants;
    private long suspendedTenants;
    private long totalUsers;
    private long totalCustomers;
    private BigDecimal estimatedPlatformRevenue;
    private Map<BusinessModule, Long> tenantsByModule;
    private Map<String, Long> tenantsByPlan;
    private List<CompanyDto> recentRegistrations;
}
