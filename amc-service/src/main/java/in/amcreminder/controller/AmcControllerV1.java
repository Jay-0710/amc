package in.amcreminder.controller;

import in.amcreminder.enums.ContractStatus;
import in.amcreminder.enums.RenewalStatus;
import in.amcreminder.model.request.CreateAmcRequest;
import in.amcreminder.model.request.PaginationQueryParams;
import in.amcreminder.model.request.RenewAmcRequest;
import in.amcreminder.model.request.UpdateAmcRequest;
import in.amcreminder.model.request.UpdateRenewalStatusRequest;
import in.amcreminder.model.response.AmcContractDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.service.AmcService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/v1/amc")
@RequiredArgsConstructor
public class AmcControllerV1 {

    private final AmcService amcService;

    @PostMapping
    public ResponseEntity<AmcContractDto> createAmc(@Valid @RequestBody CreateAmcRequest request) {
        AmcContractDto dto = amcService.createAmc(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @PutMapping("/{id}")
    public AmcContractDto updateAmc(@PathVariable String id, @Valid @RequestBody UpdateAmcRequest request) {
        return amcService.updateAmc(id, request);
    }

    @GetMapping("/{id}")
    public AmcContractDto getAmcById(@PathVariable String id) {
        return amcService.getAmcById(id);
    }

    @GetMapping
    public PaginatedResponse<AmcContractDto> searchAmcs(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) ContractStatus status,
            @RequestParam(required = false) RenewalStatus renewalStatus,
            @RequestParam(required = false) String searchNumber,
            PaginationQueryParams pagination) {
        return amcService.searchAmcs(customerId, status, renewalStatus, searchNumber, pagination);
    }

    @GetMapping("/expiring")
    public PaginatedResponse<AmcContractDto> getExpiringAmcs(
            @RequestParam(defaultValue = "30") int withinDays,
            PaginationQueryParams pagination) {
        return amcService.getExpiringAmcs(withinDays, pagination);
    }

    @GetMapping("/expired")
    public PaginatedResponse<AmcContractDto> getExpiredAmcs(PaginationQueryParams pagination) {
        return amcService.getExpiredAmcs(pagination);
    }

    @PostMapping("/{id}/renew")
    public ResponseEntity<AmcContractDto> renewAmc(@PathVariable String id, @Valid @RequestBody RenewAmcRequest request) {
        AmcContractDto dto = amcService.renewAmc(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @PostMapping("/{id}/cancel")
    public AmcContractDto cancelAmc(@PathVariable String id) {
        return amcService.cancelAmc(id);
    }

    @PatchMapping("/{id}/renewal-status")
    public AmcContractDto updateRenewalStatus(@PathVariable String id, @Valid @RequestBody UpdateRenewalStatusRequest request) {
        return amcService.updateRenewalStatus(id, request);
    }

    @GetMapping("/{id}/history")
    public Map<String, Object> getAmcHistory(@PathVariable String id) {
        return amcService.getAmcHistory(id);
    }
}
