package in.amcreminder.controller;

import in.amcreminder.model.request.PaginationQueryParams;
import in.amcreminder.model.response.AmcContractDto;
import in.amcreminder.model.response.DashboardSummaryDto;
import in.amcreminder.model.response.FollowUpDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.service.AmcService;
import in.amcreminder.service.DashboardService;
import in.amcreminder.service.FollowUpService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/dashboard")
@RequiredArgsConstructor
public class DashboardControllerV1 {

    private final DashboardService dashboardService;
    private final AmcService amcService;
    private final FollowUpService followUpService;

    @GetMapping("/summary")
    public DashboardSummaryDto getSummary() {
        return dashboardService.getDashboardSummary();
    }

    @GetMapping("/employee")
    public in.amcreminder.model.response.EmployeeDashboardDto getEmployeeDashboard() {
        return dashboardService.getEmployeeDashboard();
    }

    @GetMapping("/expiring-amcs")
    public PaginatedResponse<AmcContractDto> getExpiringAmcs(
            @RequestParam(defaultValue = "30") int withinDays,
            PaginationQueryParams pagination) {
        return amcService.getExpiringAmcs(withinDays, pagination);
    }

    @GetMapping("/expired-amcs")
    public PaginatedResponse<AmcContractDto> getExpiredAmcs(PaginationQueryParams pagination) {
        return amcService.getExpiredAmcs(pagination);
    }

    @GetMapping("/pending-followups")
    public PaginatedResponse<FollowUpDto> getPendingFollowUps(PaginationQueryParams pagination) {
        return followUpService.getPendingFollowUps(pagination);
    }
}
