package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmployeeDashboardDto {
    private String employeeId;
    private String employeeName;
    private long assignedServiceRequestsCount;
    private long assignedDeliveriesCount;
    private long completedTasksCount;
    private List<ServiceRequestDto> assignedServiceRequests;
    private List<DeliveryOrderDto> assignedDeliveries;
}
