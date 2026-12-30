package in.amcreminder.controller;

import in.amcreminder.enums.CompanyProfileState;
import in.amcreminder.model.request.AssignTenantPlanRequest;
import in.amcreminder.model.request.CreateSubscriptionPlanRequest;
import in.amcreminder.model.request.UpdateSubscriptionPlanRequest;
import in.amcreminder.model.request.UpdateTenantModuleRequest;
import in.amcreminder.model.response.CompanyDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.model.response.SubscriptionPlanDto;
import in.amcreminder.model.response.SuperAdminDashboardDto;
import in.amcreminder.model.response.TenantDetailDto;
import in.amcreminder.service.SuperAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/super-admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SuperAdminControllerV1 {

    private final SuperAdminService superAdminService;

    @GetMapping("/dashboard")
    public ResponseEntity<SuperAdminDashboardDto> getDashboard() {
        return ResponseEntity.ok(superAdminService.getDashboard());
    }

    @GetMapping("/tenants")
    public ResponseEntity<PaginatedResponse<CompanyDto>> listTenants(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(superAdminService.listTenants(search, page, size));
    }

    @GetMapping("/tenants/{id}")
    public ResponseEntity<TenantDetailDto> getTenantDetails(@PathVariable String id) {
        return ResponseEntity.ok(superAdminService.getTenantDetails(id));
    }

    @PatchMapping("/tenants/{id}/status")
    public ResponseEntity<CompanyDto> updateTenantStatus(
            @PathVariable String id,
            @RequestParam(required = false) CompanyProfileState profileState,
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(superAdminService.updateTenantStatus(id, profileState, active));
    }

    @PostMapping("/tenants/{id}/plan")
    public ResponseEntity<CompanyDto> assignSubscriptionPlan(
            @PathVariable String id,
            @Valid @RequestBody AssignTenantPlanRequest request) {
        return ResponseEntity.ok(superAdminService.assignSubscriptionPlan(id, request.getPlanId()));
    }

    @PutMapping("/tenants/{id}/modules")
    public ResponseEntity<CompanyDto> updateTenantModules(
            @PathVariable String id,
            @Valid @RequestBody UpdateTenantModuleRequest request) {
        return ResponseEntity.ok(superAdminService.updateTenantModules(id, request.getModules()));
    }

    @GetMapping("/plans")
    public ResponseEntity<List<SubscriptionPlanDto>> listSubscriptionPlans() {
        return ResponseEntity.ok(superAdminService.listSubscriptionPlans());
    }

    @PostMapping("/plans")
    public ResponseEntity<SubscriptionPlanDto> createSubscriptionPlan(
            @Valid @RequestBody CreateSubscriptionPlanRequest request) {
        SubscriptionPlanDto plan = superAdminService.createSubscriptionPlan(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(plan);
    }

    @PutMapping("/plans/{id}")
    public ResponseEntity<SubscriptionPlanDto> updateSubscriptionPlan(
            @PathVariable String id,
            @Valid @RequestBody UpdateSubscriptionPlanRequest request) {
        return ResponseEntity.ok(superAdminService.updateSubscriptionPlan(id, request));
    }
}
