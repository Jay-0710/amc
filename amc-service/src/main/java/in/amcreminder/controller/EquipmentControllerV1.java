package in.amcreminder.controller;

import in.amcreminder.enums.EquipmentCategory;
import in.amcreminder.enums.EquipmentStatus;
import in.amcreminder.model.request.CreateEquipmentRequest;
import in.amcreminder.model.request.PaginationQueryParams;
import in.amcreminder.model.request.UpdateEquipmentRequest;
import in.amcreminder.model.response.EquipmentDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.service.EquipmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/equipment")
@RequiredArgsConstructor
public class EquipmentControllerV1 {

    private final EquipmentService equipmentService;

    @PostMapping
    public ResponseEntity<EquipmentDto> createEquipment(@Valid @RequestBody CreateEquipmentRequest request) {
        EquipmentDto dto = equipmentService.createEquipment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @PutMapping("/{id}")
    public EquipmentDto updateEquipment(@PathVariable String id, @Valid @RequestBody UpdateEquipmentRequest request) {
        return equipmentService.updateEquipment(id, request);
    }

    @GetMapping("/{id}")
    public EquipmentDto getEquipmentById(@PathVariable String id) {
        return equipmentService.getEquipmentById(id);
    }

    @GetMapping("/customer/{customerId}")
    public List<EquipmentDto> listCustomerEquipment(@PathVariable String customerId) {
        return equipmentService.listCustomerEquipment(customerId);
    }

    @GetMapping
    public PaginatedResponse<EquipmentDto> searchEquipment(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) EquipmentCategory category,
            @RequestParam(required = false) EquipmentStatus status,
            PaginationQueryParams pagination) {
        return equipmentService.searchEquipment(customerId, category, status, pagination);
    }

    @GetMapping("/{id}/amc-history")
    public Map<String, Object> getEquipmentAmcHistory(@PathVariable String id) {
        return equipmentService.getEquipmentAmcHistory(id);
    }
}
