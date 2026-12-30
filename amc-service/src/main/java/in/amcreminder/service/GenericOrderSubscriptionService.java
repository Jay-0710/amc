package in.amcreminder.service;

import in.amcreminder.enums.DeliveryFrequency;
import in.amcreminder.enums.FulfillmentMode;
import in.amcreminder.enums.OrderStatus;
import in.amcreminder.enums.PaymentStatus;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.Order;
import in.amcreminder.model.entity.OrderFulfillment;
import in.amcreminder.model.entity.OrderItem;
import in.amcreminder.model.entity.OrderSubscription;
import in.amcreminder.model.entity.Product;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.repository.OrderDao;
import in.amcreminder.repository.OrderSubscriptionDao;
import in.amcreminder.repository.ProductDao;
import in.amcreminder.service.IAmcRequestContextFacade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class GenericOrderSubscriptionService {

    private final OrderSubscriptionDao subscriptionDao;
    private final ProductDao productDao;
    private final OrderDao orderDao;
    private final GenericOrderFulfillmentService fulfillmentService;
    private final ReturnableItemTrackingService returnableService;
    private final BillingLedgerService ledgerService;
    private final IAmcRequestContextFacade contextFacade;

    public OrderSubscription createSubscription(OrderSubscription subscription, UserInfo user) {
        String companyId = contextFacade.getCompanyId();
        subscription.setCompanyId(companyId);

        if (subscription.getProductId() != null) {
            Product product = productDao.findByIdForCompany(subscription.getProductId(), companyId);
            if (product != null) {
                if (subscription.getProductName() == null) {
                    subscription.setProductName(product.getProductName());
                }
                if (subscription.getUnitPrice() == null || subscription.getUnitPrice().compareTo(BigDecimal.ZERO) == 0) {
                    subscription.setUnitPrice(product.getSellingPrice());
                }
                if (subscription.getBusinessTypeCode() == null) {
                    subscription.setBusinessTypeCode(product.getBusinessTypeCode());
                }
            }
        }

        if (subscription.getStatus() == null) {
            subscription.setStatus("ACTIVE");
        }

        OrderSubscription saved = subscriptionDao.insert(subscription, user != null ? user : new UserInfo("system", "system", "System"));
        log.info("Created recurring subscription: id={}, product={}, frequency={}", saved.getId(), saved.getProductName(), saved.getFrequency());
        return saved;
    }

    public OrderSubscription updateStatus(String subscriptionId, String newStatus, UserInfo user) {
        String companyId = contextFacade.getCompanyId();
        OrderSubscription sub = subscriptionDao.findByIdForCompany(subscriptionId, companyId);
        if (sub == null) {
            throw new IllegalArgumentException("Subscription not found: " + subscriptionId);
        }
        sub.setStatus(newStatus);
        return subscriptionDao.update(sub, user);
    }

    public PaginatedResponse<OrderSubscription> searchSubscriptions(String businessTypeCode, int page, int size) {
        String companyId = contextFacade.getCompanyId();
        List<OrderSubscription> items = subscriptionDao.findByCompanyAndBusinessType(companyId, businessTypeCode, page, size);
        long total = subscriptionDao.countByCompanyAndBusinessType(companyId, businessTypeCode);
        return PaginatedResponse.<OrderSubscription>builder()
                .items(items)
                .page(page)
                .size(size)
                .totalItems(total)
                .build();
    }

    public int generateScheduledOrdersForDate(Date targetDate, String companyId) {
        List<OrderSubscription> activeSubs = subscriptionDao.findActiveSubscriptions(companyId);
        if (activeSubs.isEmpty()) {
            return 0;
        }

        Calendar cal = Calendar.getInstance();
        cal.setTime(targetDate);
        String dayOfWeek = cal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.ENGLISH).toUpperCase();
        int dayOfMonth = cal.get(Calendar.DAY_OF_MONTH);

        UserInfo system = new UserInfo("system", "system", "System Scheduler");
        int generatedCount = 0;

        for (OrderSubscription sub : activeSubs) {
            if (isEligibleForDate(sub, dayOfWeek, dayOfMonth)) {
                String dateStr = new SimpleDateFormat("yyyyMMdd").format(targetDate);
                String orderNumber = "SUB-" + sub.getBusinessTypeCode() + "-" + sub.getId().substring(0, Math.min(6, sub.getId().length())) + "-" + dateStr;

                // Idempotency: verify not already generated
                Order existing = orderDao.findByOrderNumber(orderNumber, companyId);
                if (existing != null) {
                    continue;
                }

                BigDecimal total = sub.getUnitPrice().multiply(sub.getQuantity());
                OrderItem item = OrderItem.builder()
                        .productId(sub.getProductId())
                        .productName(sub.getProductName())
                        .quantity(sub.getQuantity().intValue())
                        .unitPrice(sub.getUnitPrice())
                        .totalPrice(total)
                        .build();

                Order order = Order.builder()
                        .companyId(companyId)
                        .orderNumber(orderNumber)
                        .businessTypeCode(sub.getBusinessTypeCode())
                        .customerId(sub.getCustomerId())
                        .orderDate(targetDate)
                        .orderItems(List.of(item))
                        .subtotal(total)
                        .discount(BigDecimal.ZERO)
                        .tax(BigDecimal.ZERO)
                        .totalAmount(total)
                        .paidAmount(BigDecimal.ZERO)
                        .pendingAmount(total)
                        .paymentStatus(PaymentStatus.UNPAID)
                        .orderStatus(OrderStatus.CONFIRMED)
                        .fulfillmentMode(FulfillmentMode.DELIVERY)
                        .notes("Auto-generated from subscription " + sub.getId())
                        .build();

                Order savedOrder = orderDao.insert(order, system);

                // Create generic fulfillment stop
                OrderFulfillment fulfillment = fulfillmentService.createFulfillmentForOrder(
                        savedOrder,
                        FulfillmentMode.DELIVERY,
                        sub.getAssignedUserId(),
                        targetDate,
                        sub.getDeliveryAddress(),
                        system
                );

                // Check if product is returnable asset (e.g. water can, milk bottle)
                Product prod = sub.getProductId() != null ? productDao.findByIdForCompany(sub.getProductId(), companyId) : null;
                if (prod != null && prod.isReturnableAsset()) {
                    returnableService.issueReturnableAssets(
                            sub.getCustomerId(),
                            prod.getReturnableAssetType() != null ? prod.getReturnableAssetType() : "20L_WATER_CAN",
                            sub.getQuantity().intValue(),
                            savedOrder.getId(),
                            fulfillment.getId(),
                            "Issued on recurring delivery generation",
                            system
                    );
                }

                // Debit customer financial ledger
                ledgerService.recordCharge(
                        savedOrder.getCustomerId(),
                        "ORDER",
                        savedOrder.getId(),
                        orderNumber,
                        savedOrder.getTotalAmount(),
                        "Recurring " + sub.getBusinessTypeCode() + " order " + orderNumber
                );

                generatedCount++;
            }
        }

        log.info("Generated {} recurring orders for date {} in company {}", generatedCount, targetDate, companyId);
        return generatedCount;
    }

    private boolean isEligibleForDate(OrderSubscription sub, String dayOfWeek, int dayOfMonth) {
        if (sub.getFrequency() == DeliveryFrequency.DAILY) {
            return true;
        } else if (sub.getFrequency() == DeliveryFrequency.ALTERNATE_DAYS) {
            return (dayOfMonth % 2) != 0;
        } else if (sub.getFrequency() == DeliveryFrequency.WEEKLY) {
            return sub.getSelectedDays() != null && sub.getSelectedDays().contains(dayOfWeek);
        }
        return false;
    }
}
