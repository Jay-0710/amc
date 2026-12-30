package in.amcreminder.service;

import in.amcreminder.enums.FulfillmentMode;
import in.amcreminder.enums.FulfillmentStatus;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.Order;
import in.amcreminder.model.entity.OrderFulfillment;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.repository.OrderDao;
import in.amcreminder.repository.OrderFulfillmentDao;
import in.amcreminder.service.IAmcRequestContextFacade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class GenericOrderFulfillmentService {

    private final OrderFulfillmentDao fulfillmentDao;
    private final OrderDao orderDao;
    private final ReturnableItemTrackingService returnableService;
    private final IAmcRequestContextFacade contextFacade;

    public OrderFulfillment createFulfillmentForOrder(Order order, FulfillmentMode mode,
                                                      String assignedUserId, Date scheduledDate,
                                                      String address, UserInfo user) {
        String companyId = order.getCompanyId() != null ? order.getCompanyId() : contextFacade.getCompanyId();
        OrderFulfillment fulfillment = OrderFulfillment.builder()
                .companyId(companyId)
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerId(order.getCustomerId())
                .businessTypeCode(order.getBusinessTypeCode() != null ? order.getBusinessTypeCode() : "ORDER_DELIVERY")
                .fulfillmentMode(mode != null ? mode : order.getFulfillmentMode())
                .assignedUserId(assignedUserId)
                .scheduledDate(scheduledDate != null ? scheduledDate : new Date())
                .status(FulfillmentStatus.SCHEDULED)
                .deliveryAddress(address)
                .deliveredQuantity(BigDecimal.valueOf(order.getOrderItems().size()))
                .build();

        OrderFulfillment saved = fulfillmentDao.insert(fulfillment, user != null ? user : new UserInfo("system", "system", "System"));
        log.info("Created generic fulfillment: id={}, order={}, mode={}", saved.getId(), order.getOrderNumber(), saved.getFulfillmentMode());
        return saved;
    }

    public OrderFulfillment updateStatus(String fulfillmentId, FulfillmentStatus newStatus,
                                         String failureReason, Integer returnableItemsCollected,
                                         String notes, UserInfo user) {
        String companyId = contextFacade.getCompanyId();
        OrderFulfillment fulfillment = fulfillmentDao.findByIdForCompany(fulfillmentId, companyId);
        if (fulfillment == null) {
            throw new IllegalArgumentException("Fulfillment not found: " + fulfillmentId);
        }

        fulfillment.setStatus(newStatus);
        if (newStatus == FulfillmentStatus.COMPLETED) {
            fulfillment.setCompletedDate(new Date());
            if (returnableItemsCollected != null && returnableItemsCollected > 0) {
                fulfillment.setReturnableItemsCollected(returnableItemsCollected);
                returnableService.recordReturnAssets(
                        fulfillment.getCustomerId(),
                        "20L_WATER_CAN",
                        returnableItemsCollected,
                        fulfillment.getId(),
                        "Collected on completion of fulfillment " + fulfillment.getId(),
                        user
                );
            }
        } else if (newStatus == FulfillmentStatus.FAILED) {
            fulfillment.setFailureReason(failureReason);
        }

        if (notes != null) {
            fulfillment.setNotes(notes);
        }

        OrderFulfillment updated = fulfillmentDao.update(fulfillment, user);
        log.info("Updated fulfillment {} to status {}", fulfillmentId, newStatus);
        return updated;
    }

    public OrderFulfillment assignEmployee(String fulfillmentId, String employeeId, UserInfo user) {
        String companyId = contextFacade.getCompanyId();
        OrderFulfillment fulfillment = fulfillmentDao.findByIdForCompany(fulfillmentId, companyId);
        if (fulfillment == null) {
            throw new IllegalArgumentException("Fulfillment not found: " + fulfillmentId);
        }
        fulfillment.setAssignedUserId(employeeId);
        return fulfillmentDao.update(fulfillment, user);
    }

    public PaginatedResponse<OrderFulfillment> searchFulfillments(String businessTypeCode,
                                                                 FulfillmentStatus status,
                                                                 String assignedUserId,
                                                                 Date start, Date end,
                                                                 int page, int size) {
        String companyId = contextFacade.getCompanyId();
        List<OrderFulfillment> items = fulfillmentDao.findFulfillments(companyId, businessTypeCode, status, assignedUserId, start, end, page, size);
        long total = fulfillmentDao.countFulfillments(companyId, businessTypeCode, status, assignedUserId, start, end);
        return PaginatedResponse.<OrderFulfillment>builder()
                .items(items)
                .page(page)
                .size(size)
                .totalItems(total)
                .build();
    }
}
