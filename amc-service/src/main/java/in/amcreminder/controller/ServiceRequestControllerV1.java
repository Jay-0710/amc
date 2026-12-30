package in.amcreminder.controller;

import in.amcreminder.enums.ServiceRequestStatus;
import in.amcreminder.model.request.AssignServiceRequest;
import in.amcreminder.model.request.CompleteServiceRequest;
import in.amcreminder.model.request.CreateServiceRequest;
import in.amcreminder.model.request.UpdateServiceRequest;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.model.response.ServiceRequestDto;
import in.amcreminder.service.ServiceRequestService;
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

@RestController
@RequestMapping({"/v1/service-requests", "/v1/service-request"})
@RequiredArgsConstructor
public class ServiceRequestControllerV1 {

    private final ServiceRequestService serviceRequestService;

    @PostMapping
    public ResponseEntity<ServiceRequestDto> createServiceRequest(@Valid @RequestBody CreateServiceRequest request) {
        ServiceRequestDto dto = serviceRequestService.createServiceRequest(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping
    public ResponseEntity<PaginatedResponse<ServiceRequestDto>> searchServiceRequests(
            @RequestParam(required = false) ServiceRequestStatus status,
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) String equipmentId,
            @RequestParam(required = false) String assignedUserId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(serviceRequestService.searchServiceRequests(status, customerId, equipmentId, assignedUserId, search, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceRequestDto> getServiceRequestById(@PathVariable String id) {
        return ResponseEntity.ok(serviceRequestService.getServiceRequestById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceRequestDto> updateServiceRequest(@PathVariable String id, @RequestBody UpdateServiceRequest request) {
        return ResponseEntity.ok(serviceRequestService.updateServiceRequest(id, request));
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<ServiceRequestDto> assignTechnician(@PathVariable String id, @Valid @RequestBody AssignServiceRequest request) {
        return ResponseEntity.ok(serviceRequestService.assignTechnician(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ServiceRequestDto> updateStatus(@PathVariable String id, @RequestParam ServiceRequestStatus status) {
        return ResponseEntity.ok(serviceRequestService.updateStatus(id, status));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<ServiceRequestDto> completeServiceRequest(@PathVariable String id, @RequestBody(required = false) CompleteServiceRequest request) {
        return ResponseEntity.ok(serviceRequestService.completeServiceRequest(id, request));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ServiceRequestDto> cancelServiceRequest(@PathVariable String id, @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(serviceRequestService.cancelServiceRequest(id, reason));
    }
}
