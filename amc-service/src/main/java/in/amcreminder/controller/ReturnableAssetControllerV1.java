package in.amcreminder.controller;

import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.ReturnableItemLedger;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.service.IAmcRequestContextFacade;
import in.amcreminder.service.ReturnableItemTrackingService;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/v1/returnables")
@RequiredArgsConstructor
public class ReturnableAssetControllerV1 {

    private final ReturnableItemTrackingService returnableService;
    private final IAmcRequestContextFacade contextFacade;

    @GetMapping("/balance/{customerId}")
    public ResponseEntity<Map<String, Object>> getCustomerAssetBalance(
            @PathVariable String customerId,
            @RequestParam(defaultValue = "20L_WATER_CAN") String assetType) {
        int balance = returnableService.getCustomerAssetBalance(customerId, assetType);
        return ResponseEntity.ok(Map.of("customerId", customerId, "assetType", assetType, "outstandingBalance", balance));
    }

    @GetMapping("/ledger/{customerId}")
    public ResponseEntity<PaginatedResponse<ReturnableItemLedger>> getCustomerAssetLedger(
            @PathVariable String customerId,
            @RequestParam(required = false) String assetType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(returnableService.getCustomerAssetLedger(customerId, assetType, page, size));
    }

    @PostMapping("/return")
    public ResponseEntity<ReturnableItemLedger> recordReturn(
            @RequestParam String customerId,
            @RequestParam(defaultValue = "20L_WATER_CAN") String assetType,
            @RequestParam int quantity,
            @RequestParam(required = false) String notes) {
        User user = contextFacade.getUser();
        UserInfo userInfo = user != null ? UserInfoFactory.create(user) : new UserInfo("admin", "admin", "Admin");
        ReturnableItemLedger entry = returnableService.recordReturnAssets(customerId, assetType, quantity, null, notes, userInfo);
        return ResponseEntity.ok(entry);
    }
}
