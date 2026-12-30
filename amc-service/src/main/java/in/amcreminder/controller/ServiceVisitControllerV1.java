package in.amcreminder.controller;

import in.amcreminder.model.request.CreateServiceVisitRequest;
import in.amcreminder.model.response.ServiceVisitDto;
import in.amcreminder.service.ServiceVisitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/v1/service-visits", "/v1/service-visit"})
@RequiredArgsConstructor
public class ServiceVisitControllerV1 {

    private final ServiceVisitService serviceVisitService;

    @PostMapping
    public ResponseEntity<ServiceVisitDto> createVisit(@Valid @RequestBody CreateServiceVisitRequest request) {
        ServiceVisitDto dto = serviceVisitService.createVisit(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/service-request/{serviceRequestId}")
    public ResponseEntity<List<ServiceVisitDto>> listVisitsForRequest(@PathVariable String serviceRequestId) {
        return ResponseEntity.ok(serviceVisitService.listVisitsForRequest(serviceRequestId));
    }

    @GetMapping
    public ResponseEntity<List<ServiceVisitDto>> listVisits(
            @RequestParam(required = false) String serviceRequestId,
            @RequestParam(required = false) String employeeUserId) {
        if (serviceRequestId != null) {
            return ResponseEntity.ok(serviceVisitService.listVisitsForRequest(serviceRequestId));
        }
        if (employeeUserId != null) {
            return ResponseEntity.ok(serviceVisitService.listVisitsByEmployee(employeeUserId));
        }
        return ResponseEntity.ok(List.of());
    }
}
