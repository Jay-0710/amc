package in.amcreminder.controller;

import in.amcreminder.enums.DeliveryStatus;
import in.amcreminder.model.request.AssignDeliveryRequest;
import in.amcreminder.model.request.CompleteDeliveryRequest;
import in.amcreminder.model.request.CreateWaterSubscriptionRequest;
import in.amcreminder.model.response.CustomerCanBalanceDto;
import in.amcreminder.model.response.DeliveryOrderDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.model.response.WaterSubscriptionDto;
import in.amcreminder.service.WaterDeliveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/water-delivery")
@RequiredArgsConstructor
public class WaterDeliveryControllerV1 {

    private final WaterDeliveryService waterDeliveryService;

    @PostMapping("/subscriptions")
    public ResponseEntity<WaterSubscriptionDto> createSubscription(@Valid @RequestBody CreateWaterSubscriptionRequest request) {
        WaterSubscriptionDto dto = waterDeliveryService.createSubscription(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/subscriptions")
    public ResponseEntity<List<WaterSubscriptionDto>> listSubscriptions() {
        return ResponseEntity.ok(waterDeliveryService.listSubscriptions());
    }

    @GetMapping("/subscriptions/{id}")
    public ResponseEntity<WaterSubscriptionDto> getSubscriptionById(@PathVariable String id) {
        return ResponseEntity.ok(waterDeliveryService.getSubscriptionById(id));
    }

    @PatchMapping("/subscriptions/{id}/status")
    public ResponseEntity<WaterSubscriptionDto> updateSubscriptionStatus(@PathVariable String id, @RequestParam String status) {
        return ResponseEntity.ok(waterDeliveryService.updateSubscriptionStatus(id, status));
    }

    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generateDeliveries(@RequestParam(required = false) String date) {
        int count = waterDeliveryService.generateDailyDeliveries(date);
        return ResponseEntity.ok(Map.of("message", "Generated " + count + " delivery orders", "generatedCount", count));
    }

    @GetMapping("/orders")
    public ResponseEntity<PaginatedResponse<DeliveryOrderDto>> searchDeliveries(
            @RequestParam(required = false) String deliveryDate,
            @RequestParam(required = false) DeliveryStatus status,
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) String assignedUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(waterDeliveryService.searchDeliveries(deliveryDate, status, customerId, assignedUserId, page, size));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<DeliveryOrderDto> getDeliveryById(@PathVariable String id) {
        return ResponseEntity.ok(waterDeliveryService.getDeliveryById(id));
    }

    @PostMapping("/orders/{id}/assign")
    public ResponseEntity<DeliveryOrderDto> assignDelivery(@PathVariable String id, @Valid @RequestBody AssignDeliveryRequest request) {
        return ResponseEntity.ok(waterDeliveryService.assignDelivery(id, request));
    }

    @PatchMapping("/orders/{id}/status")
    public ResponseEntity<DeliveryOrderDto> updateDeliveryStatus(@PathVariable String id, @RequestParam DeliveryStatus status) {
        return ResponseEntity.ok(waterDeliveryService.updateDeliveryStatus(id, status));
    }

    @PostMapping("/orders/{id}/complete")
    public ResponseEntity<DeliveryOrderDto> completeDelivery(@PathVariable String id, @RequestBody CompleteDeliveryRequest request) {
        return ResponseEntity.ok(waterDeliveryService.completeDelivery(id, request));
    }

    @GetMapping("/cans/customer/{customerId}")
    public ResponseEntity<CustomerCanBalanceDto> getCustomerCanBalance(@PathVariable String customerId) {
        return ResponseEntity.ok(waterDeliveryService.getCustomerCanBalance(customerId));
    }
}
