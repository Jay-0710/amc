package in.amcreminder.controller;

import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.OrderSubscription;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.service.GenericOrderSubscriptionService;
import in.amcreminder.service.IAmcRequestContextFacade;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/v1/order-subscriptions")
@RequiredArgsConstructor
public class OrderSubscriptionControllerV1 {

    private final GenericOrderSubscriptionService subscriptionService;
    private final IAmcRequestContextFacade contextFacade;

    @GetMapping
    public ResponseEntity<PaginatedResponse<OrderSubscription>> listSubscriptions(
            @RequestParam(required = false) String businessTypeCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(subscriptionService.searchSubscriptions(businessTypeCode, page, size));
    }

    @PostMapping
    public ResponseEntity<OrderSubscription> createSubscription(@RequestBody OrderSubscription subscription) {
        User user = contextFacade.getUser();
        UserInfo userInfo = user != null ? UserInfoFactory.create(user) : new UserInfo("admin", "admin", "Admin");
        return ResponseEntity.status(HttpStatus.CREATED).body(subscriptionService.createSubscription(subscription, userInfo));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderSubscription> updateStatus(@PathVariable String id, @RequestParam String status) {
        User user = contextFacade.getUser();
        UserInfo userInfo = user != null ? UserInfoFactory.create(user) : new UserInfo("admin", "admin", "Admin");
        return ResponseEntity.ok(subscriptionService.updateStatus(id, status, userInfo));
    }

    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generateScheduledOrders(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date targetDate) {
        Date date = targetDate != null ? targetDate : new Date();
        String companyId = contextFacade.getCompanyId();
        int count = subscriptionService.generateScheduledOrdersForDate(date, companyId);
        return ResponseEntity.ok(Map.of("generatedOrders", count, "targetDate", date));
    }
}
