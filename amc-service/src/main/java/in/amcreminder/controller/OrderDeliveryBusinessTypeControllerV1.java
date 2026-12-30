package in.amcreminder.controller;

import in.amcreminder.enums.FulfillmentMode;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.OrderDeliveryBusinessType;
import in.amcreminder.model.entity.User;
import in.amcreminder.service.IAmcRequestContextFacade;
import in.amcreminder.service.OrderDeliveryBusinessTypeService;
import in.amcreminder.util.UserInfoFactory;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/business-types")
@RequiredArgsConstructor
public class OrderDeliveryBusinessTypeControllerV1 {

    private final OrderDeliveryBusinessTypeService businessTypeService;
    private final IAmcRequestContextFacade contextFacade;

    @GetMapping
    public ResponseEntity<List<OrderDeliveryBusinessType>> listActiveBusinessTypes() {
        return ResponseEntity.ok(businessTypeService.getActiveBusinessTypes());
    }

    @GetMapping("/{code}")
    public ResponseEntity<OrderDeliveryBusinessType> getBusinessType(@PathVariable String code) {
        OrderDeliveryBusinessType bType = businessTypeService.getByCode(code.toUpperCase());
        if (bType == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(bType);
    }

    @PostMapping
    public ResponseEntity<OrderDeliveryBusinessType> createBusinessType(@RequestBody CreateBusinessTypeRequest request) {
        User user = contextFacade.getUser();
        UserInfo userInfo = user != null ? UserInfoFactory.create(user) : new UserInfo("admin", "admin", "Admin");
        OrderDeliveryBusinessType created = businessTypeService.createBusinessType(
                request.getCode(),
                request.getDisplayName(),
                request.getDescription(),
                request.getDefaultFulfillmentMode(),
                request.isSupportsReturnableContainers(),
                request.isSupportsRecurringSubscription(),
                userInfo
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Getter
    @Setter
    public static class CreateBusinessTypeRequest {
        private String code;
        private String displayName;
        private String description;
        private FulfillmentMode defaultFulfillmentMode;
        private boolean supportsReturnableContainers;
        private boolean supportsRecurringSubscription;
    }
}
