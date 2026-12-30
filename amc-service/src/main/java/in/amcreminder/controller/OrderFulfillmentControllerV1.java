package in.amcreminder.controller;

import in.amcreminder.enums.FulfillmentStatus;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.OrderFulfillment;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.service.GenericOrderFulfillmentService;
import in.amcreminder.service.IAmcRequestContextFacade;
import in.amcreminder.util.UserInfoFactory;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

@RestController
@RequestMapping("/v1/fulfillments")
@RequiredArgsConstructor
public class OrderFulfillmentControllerV1 {

    private final GenericOrderFulfillmentService fulfillmentService;
    private final IAmcRequestContextFacade contextFacade;

    @GetMapping
    public ResponseEntity<PaginatedResponse<OrderFulfillment>> listFulfillments(
            @RequestParam(required = false) String businessTypeCode,
            @RequestParam(required = false) FulfillmentStatus status,
            @RequestParam(required = false) String assignedUserId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(fulfillmentService.searchFulfillments(businessTypeCode, status, assignedUserId, startDate, endDate, page, size));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderFulfillment> updateStatus(
            @PathVariable String id,
            @RequestParam FulfillmentStatus status,
            @RequestParam(required = false) String failureReason,
            @RequestParam(required = false) Integer returnableItemsCollected,
            @RequestParam(required = false) String notes) {
        User user = contextFacade.getUser();
        UserInfo userInfo = user != null ? UserInfoFactory.create(user) : new UserInfo("admin", "admin", "Admin");
        return ResponseEntity.ok(fulfillmentService.updateStatus(id, status, failureReason, returnableItemsCollected, notes, userInfo));
    }

    @PatchMapping("/{id}/assign")
    public ResponseEntity<OrderFulfillment> assignEmployee(
            @PathVariable String id,
            @RequestParam String employeeId) {
        User user = contextFacade.getUser();
        UserInfo userInfo = user != null ? UserInfoFactory.create(user) : new UserInfo("admin", "admin", "Admin");
        return ResponseEntity.ok(fulfillmentService.assignEmployee(id, employeeId, userInfo));
    }
}
