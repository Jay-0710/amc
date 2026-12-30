package in.amcreminder.controller;

import in.amcreminder.enums.OrderStatus;
import in.amcreminder.enums.OrderType;
import in.amcreminder.enums.PaymentStatus;
import in.amcreminder.model.request.CreateOrderRequest;
import in.amcreminder.model.request.RecordOrderPaymentRequest;
import in.amcreminder.model.request.UpdateOrderStatusRequest;
import in.amcreminder.model.response.OrderDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.service.OrderService;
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

@RestController
@RequestMapping({"/v1/orders", "/v1/order"})
@RequiredArgsConstructor
public class OrderControllerV1 {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderDto> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        OrderDto dto = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping
    public ResponseEntity<PaginatedResponse<OrderDto>> searchOrders(
            @RequestParam(required = false) OrderType orderType,
            @RequestParam(required = false) OrderStatus orderStatus,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(orderService.searchOrders(orderType, orderStatus, paymentStatus, customerId, search, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable String id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderDto> updateOrderStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request));
    }

    @PostMapping("/{id}/payment")
    public ResponseEntity<OrderDto> recordPayment(
            @PathVariable String id,
            @Valid @RequestBody RecordOrderPaymentRequest request) {
        return ResponseEntity.ok(orderService.recordPayment(id, request));
    }
}
