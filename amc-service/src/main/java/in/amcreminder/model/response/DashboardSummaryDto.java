package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DashboardSummaryDto {
    private long totalCustomers;
    private long totalEmployees;

    // Service & AMC Metrics
    private long activeAmcs;
    private long expiringAmcs30Days;
    private long expiredAmcs;
    private long pendingFollowUps;
    private long todayServiceRequests;
    private long pendingServiceRequests;
    private long completedServiceRequests;
    private BigDecimal renewalRevenue;
    private double conversionRate;
    private ReminderDeliveryStats reminderStats;

    // Order & Delivery Metrics
    private long todayOrders;
    private long pendingOrders;
    private long readyOrders;
    private long todayDeliveries;
    private long pendingDeliveries;
    private BigDecimal outstandingCustomerPayments;
    private BigDecimal totalRevenue;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ToString
    public static class ReminderDeliveryStats {
        private long submitted;
        private long delivered;
        private long failed;
        private long pending;
    }
}
