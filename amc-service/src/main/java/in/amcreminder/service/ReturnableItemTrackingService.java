package in.amcreminder.service;

import in.amcreminder.enums.ReturnableTransactionType;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.ReturnableItemLedger;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.repository.ReturnableItemLedgerDao;
import in.amcreminder.service.IAmcRequestContextFacade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReturnableItemTrackingService {

    private final ReturnableItemLedgerDao returnableDao;
    private final IAmcRequestContextFacade contextFacade;

    public int getCustomerAssetBalance(String customerId, String assetType) {
        String companyId = contextFacade.getCompanyId();
        ReturnableItemLedger latest = returnableDao.findLatestCustomerEntry(companyId, customerId, assetType);
        return latest != null ? latest.getRunningBalance() : 0;
    }

    public ReturnableItemLedger issueReturnableAssets(String customerId, String assetType, int quantity,
                                                      String orderId, String fulfillmentId, String notes, UserInfo user) {
        if (quantity <= 0) return null;
        String companyId = contextFacade.getCompanyId();
        int currentBalance = getCustomerAssetBalance(customerId, assetType);
        int newBalance = currentBalance + quantity;

        ReturnableItemLedger entry = ReturnableItemLedger.builder()
                .companyId(companyId)
                .customerId(customerId)
                .assetType(assetType != null ? assetType : "20L_WATER_CAN")
                .orderId(orderId)
                .fulfillmentId(fulfillmentId)
                .transactionDate(new Date())
                .transactionType(ReturnableTransactionType.ISSUED)
                .quantityIssued(quantity)
                .quantityReturned(0)
                .runningBalance(newBalance)
                .notes(notes)
                .recordedBy(user != null ? user.getUserId() : "SYSTEM")
                .build();

        ReturnableItemLedger saved = returnableDao.insert(entry, user != null ? user : new UserInfo("system", "system", "System"));
        log.info("Issued {} returnable assets ({}) to customer {}. New balance: {}", quantity, assetType, customerId, newBalance);
        return saved;
    }

    public ReturnableItemLedger recordReturnAssets(String customerId, String assetType, int quantity,
                                                   String fulfillmentId, String notes, UserInfo user) {
        if (quantity <= 0) return null;
        String companyId = contextFacade.getCompanyId();
        int currentBalance = getCustomerAssetBalance(customerId, assetType);
        int newBalance = Math.max(0, currentBalance - quantity);

        ReturnableItemLedger entry = ReturnableItemLedger.builder()
                .companyId(companyId)
                .customerId(customerId)
                .assetType(assetType != null ? assetType : "20L_WATER_CAN")
                .fulfillmentId(fulfillmentId)
                .transactionDate(new Date())
                .transactionType(ReturnableTransactionType.RETURNED)
                .quantityIssued(0)
                .quantityReturned(quantity)
                .runningBalance(newBalance)
                .notes(notes)
                .recordedBy(user != null ? user.getUserId() : "SYSTEM")
                .build();

        ReturnableItemLedger saved = returnableDao.insert(entry, user != null ? user : new UserInfo("system", "system", "System"));
        log.info("Recorded {} returned assets ({}) from customer {}. New balance: {}", quantity, assetType, customerId, newBalance);
        return saved;
    }

    public PaginatedResponse<ReturnableItemLedger> getCustomerAssetLedger(String customerId, String assetType, int page, int size) {
        String companyId = contextFacade.getCompanyId();
        List<ReturnableItemLedger> items = returnableDao.findCustomerTransactions(companyId, customerId, assetType, page, size);
        long total = returnableDao.countCustomerTransactions(companyId, customerId, assetType);
        return PaginatedResponse.<ReturnableItemLedger>builder()
                .items(items)
                .page(page)
                .size(size)
                .totalItems(total)
                .build();
    }
}
