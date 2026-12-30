package in.amcreminder.service;

import in.amcreminder.enums.FulfillmentMode;
import in.amcreminder.enums.FulfillmentStatus;
import in.amcreminder.enums.OrderStatus;
import in.amcreminder.enums.OrderType;
import in.amcreminder.enums.PaymentStatus;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.Order;
import in.amcreminder.model.entity.OrderFulfillment;
import in.amcreminder.model.entity.OrderItem;
import in.amcreminder.model.entity.OrderStatusHistory;
import in.amcreminder.model.entity.Product;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.request.CreateOrderRequest;
import in.amcreminder.model.request.OrderItemRequest;
import in.amcreminder.model.request.RecordOrderPaymentRequest;
import in.amcreminder.model.request.RecordPaymentRequest;
import in.amcreminder.model.request.UpdateOrderStatusRequest;
import in.amcreminder.model.response.OrderDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.OrderDao;
import in.amcreminder.repository.ProductDao;
import in.amcreminder.util.PaginatedResponseUtil;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderDao orderDao;
    private final CustomerDao customerDao;
    private final ProductDao productDao;
    private final IAmcRequestContextFacade contextFacade;
    private final GenericPricingService pricingService;
    private final GenericOrderFulfillmentService fulfillmentService;
    private final ReturnableItemTrackingService returnableService;
    private final BillingLedgerService ledgerService;

    public OrderDto createOrder(CreateOrderRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        Customer customer = customerDao.findByIdForCompany(request.getCustomerId(), companyId);
        if (customer == null) {
            throw AmcException.notFound("Customer not found in your company: " + request.getCustomerId());
        }

        // Build item snapshots and calculate item totals using GenericPricingService
        List<OrderItem> items = new ArrayList<>();
        int returnableItemsCount = 0;
        String returnableAssetType = "20L_WATER_CAN";

        for (OrderItemRequest itemReq : request.getItems()) {
            BigDecimal lineTotal = pricingService.calculateItemTotal(itemReq.getQuantity(), itemReq.getUnitPrice());

            Product product = null;
            if (StringUtils.isNotBlank(itemReq.getProductId())) {
                product = productDao.findByIdForCompany(itemReq.getProductId(), companyId);
            }

            if (product != null && product.isReturnableAsset()) {
                returnableItemsCount += itemReq.getQuantity();
                if (product.getReturnableAssetType() != null) {
                    returnableAssetType = product.getReturnableAssetType();
                }
            }

            String productName = StringUtils.isNotBlank(itemReq.getItemName())
                    ? itemReq.getItemName().trim()
                    : (product != null ? product.getProductName() : "Item");

            String unit = product != null && StringUtils.isNotBlank(product.getUnit())
                    ? product.getUnit()
                    : "PIECE";

            items.add(OrderItem.builder()
                    .productId(itemReq.getProductId())
                    .productName(productName)
                    .itemName(productName)
                    .description(product != null ? product.getDescription() : null)
                    .quantity(itemReq.getQuantity())
                    .unit(unit)
                    .unitPrice(itemReq.getUnitPrice())
                    .totalPrice(lineTotal)
                    .notes(itemReq.getNotes())
                    .build());
        }

        BigDecimal subtotal = pricingService.calculateSubtotal(items);
        BigDecimal discount = request.getDiscount() != null ? request.getDiscount() : BigDecimal.ZERO;
        BigDecimal tax = request.getTax() != null ? request.getTax() : BigDecimal.ZERO;
        BigDecimal totalAmount = pricingService.calculateTotalAmount(subtotal, discount, tax);

        BigDecimal paidAmount = request.getPaidAmount() != null ? request.getPaidAmount() : BigDecimal.ZERO;
        if (paidAmount.compareTo(totalAmount) > 0) {
            paidAmount = totalAmount;
        }
        BigDecimal pendingAmount = pricingService.calculatePendingAmount(totalAmount, paidAmount);

        PaymentStatus paymentStatus = PaymentStatus.UNPAID;
        if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            if (pendingAmount.compareTo(BigDecimal.ZERO) <= 0) {
                paymentStatus = PaymentStatus.PAID;
            } else {
                paymentStatus = PaymentStatus.PARTIALLY_PAID;
            }
        }

        String orderNumber = orderDao.generateOrderNumber(companyId);
        FulfillmentMode mode = request.getFulfillmentMode() != null
                ? request.getFulfillmentMode()
                : FulfillmentMode.CUSTOMER_COLLECTION;

        String businessTypeCode = StringUtils.isNotBlank(request.getBusinessTypeCode())
                ? request.getBusinessTypeCode().trim().toUpperCase()
                : (request.getOrderType() != null ? request.getOrderType().name() : "LAUNDRY");

        // Initial status history entry
        OrderStatus initialStatus = OrderStatus.CREATED;
        List<OrderStatusHistory> history = new ArrayList<>();
        history.add(OrderStatusHistory.builder()
                .previousStatus(null)
                .newStatus(initialStatus)
                .updatedBy(currentUser != null ? currentUser.getFullName() : "System")
                .updateTime(new Date())
                .notes("Order created: " + orderNumber)
                .build());

        Order order = Order.builder()
                .companyId(companyId)
                .orderNumber(orderNumber)
                .businessTypeCode(businessTypeCode)
                .customerId(customer.get_id())
                .orderType(request.getOrderType() != null ? request.getOrderType() : OrderType.LAUNDRY)
                .orderDate(request.getOrderDate() != null ? request.getOrderDate() : new Date())
                .orderItems(items)
                .subtotal(subtotal)
                .discount(discount)
                .tax(tax)
                .totalAmount(totalAmount)
                .paidAmount(paidAmount)
                .pendingAmount(pendingAmount)
                .paymentStatus(paymentStatus)
                .orderStatus(initialStatus)
                .fulfillmentMode(mode)
                .statusHistory(history)
                .paymentMethod(request.getPaymentMethod())
                .paymentReference(request.getPaymentReference())
                .notes(request.getNotes())
                .build();

        order = orderDao.insert(order, userInfo);
        log.info("Generic order created successfully: id={}, orderNumber={}, total={}, businessType={}",
                order.get_id(), orderNumber, totalAmount, businessTypeCode);

        // Auto-create fulfillment record
        OrderFulfillment fulfillment = fulfillmentService.createFulfillmentForOrder(
                order,
                mode,
                request.getAssignedUserId(),
                order.getOrderDate(),
                StringUtils.isNotBlank(request.getDeliveryAddress()) ? request.getDeliveryAddress() : customer.getAddress(),
                userInfo
        );

        // Auto-issue returnable containers if order items include returnable assets
        if (returnableItemsCount > 0) {
            returnableService.issueReturnableAssets(
                    customer.get_id(),
                    returnableAssetType,
                    returnableItemsCount,
                    order.get_id(),
                    fulfillment.getId(),
                    "Issued with order " + orderNumber,
                    userInfo
            );
        }

        // Post order debit to unified financial ledger
        ledgerService.recordCharge(
                customer.get_id(),
                "ORDER",
                order.get_id(),
                orderNumber,
                totalAmount,
                businessTypeCode + " Order " + orderNumber
        );

        // If upfront payment was made, post payment credit
        if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            ledgerService.recordPayment(RecordPaymentRequest.builder()
                    .customerId(customer.get_id())
                    .amount(paidAmount)
                    .paymentMethod(request.getPaymentMethod())
                    .paymentReference(request.getPaymentReference())
                    .referenceType("ORDER")
                    .referenceId(order.get_id())
                    .description("Upfront payment for order " + orderNumber)
                    .build());
        }

        return mapToDto(order, customer);
    }

    public OrderDto updateOrderStatus(String id, UpdateOrderStatusRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        Order order = orderDao.findByIdForCompany(id, companyId);
        if (order == null) {
            throw AmcException.notFound("Order not found with id: " + id);
        }

        OrderStatus previousStatus = order.getOrderStatus();
        OrderStatus newStatus = request.getOrderStatus();

        if (previousStatus != newStatus) {
            order.setOrderStatus(newStatus);
            if (newStatus == OrderStatus.READY || newStatus == OrderStatus.READY_FOR_PICKUP) {
                if (order.getReadyAt() == null) order.setReadyAt(new Date());
            } else if (newStatus == OrderStatus.DELIVERED || newStatus == OrderStatus.COMPLETED) {
                if (order.getDeliveredAt() == null) order.setDeliveredAt(new Date());
            }

            // Append to status history
            if (order.getStatusHistory() == null) {
                order.setStatusHistory(new ArrayList<>());
            }
            order.getStatusHistory().add(OrderStatusHistory.builder()
                    .previousStatus(previousStatus)
                    .newStatus(newStatus)
                    .updatedBy(currentUser != null ? currentUser.getFullName() : "System")
                    .updateTime(new Date())
                    .notes(request.getNotes())
                    .build());
        }

        if (request.getNotes() != null) {
            order.setNotes(order.getNotes() != null ? order.getNotes() + " | " + request.getNotes() : request.getNotes());
        }

        order = orderDao.update(order, UserInfoFactory.create(currentUser));
        return mapToDto(order);
    }

    public OrderDto recordPayment(String id, RecordOrderPaymentRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        Order order = orderDao.findByIdForCompany(id, companyId);
        if (order == null) {
            throw AmcException.notFound("Order not found with id: " + id);
        }

        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw AmcException.badRequest("Cannot record payment for a cancelled order");
        }

        BigDecimal newPaid = order.getPaidAmount().add(request.getAmount());
        if (newPaid.compareTo(order.getTotalAmount()) > 0) {
            newPaid = order.getTotalAmount();
        }
        BigDecimal newPending = pricingService.calculatePendingAmount(order.getTotalAmount(), newPaid);

        order.setPaidAmount(newPaid);
        order.setPendingAmount(newPending);
        order.setPaymentMethod(request.getPaymentMethod());
        if (request.getPaymentReference() != null) {
            order.setPaymentReference(request.getPaymentReference());
        }

        if (newPending.compareTo(BigDecimal.ZERO) <= 0) {
            order.setPaymentStatus(PaymentStatus.PAID);
        } else {
            order.setPaymentStatus(PaymentStatus.PARTIALLY_PAID);
        }

        order = orderDao.update(order, UserInfoFactory.create(currentUser));
        log.info("Payment recorded for order {}: amount={}, remainingPending={}", id, request.getAmount(), newPending);

        // Post payment credit to customer financial ledger
        ledgerService.recordPayment(RecordPaymentRequest.builder()
                .customerId(order.getCustomerId())
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .paymentReference(request.getPaymentReference())
                .referenceType("ORDER")
                .referenceId(order.get_id())
                .description("Payment against order " + order.getOrderNumber())
                .build());

        return mapToDto(order);
    }

    public OrderDto getOrderById(String id) {
        String companyId = contextFacade.getCompanyId();
        Order order = orderDao.findByIdForCompany(id, companyId);
        if (order == null) {
            throw AmcException.notFound("Order not found with id: " + id);
        }
        return mapToDto(order);
    }

    public PaginatedResponse<OrderDto> searchOrders(OrderType orderType, OrderStatus orderStatus,
                                                    PaymentStatus paymentStatus, String customerId,
                                                    String search, int page, int size) {
        String companyId = contextFacade.getCompanyId();
        List<Order> orders = orderDao.searchOrders(companyId, orderType, orderStatus, paymentStatus, customerId, search, page, size);
        long total = orderDao.countSearchOrders(companyId, orderType, orderStatus, paymentStatus, customerId, search);

        List<OrderDto> dtos = orders.stream().map(this::mapToDto).collect(Collectors.toList());
        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, total);
    }

    private OrderDto mapToDto(Order order) {
        Customer customer = customerDao.findByIdForCompany(order.getCustomerId(), order.getCompanyId());
        return mapToDto(order, customer);
    }

    private OrderDto mapToDto(Order order, Customer customer) {
        return OrderDto.builder()
                .id(order.get_id())
                .companyId(order.getCompanyId())
                .orderNumber(order.getOrderNumber())
                .businessTypeCode(order.getBusinessTypeCode())
                .customerId(order.getCustomerId())
                .customerName(customer != null ? customer.getName() : "Unknown")
                .customerPhone(customer != null ? customer.getPhone() : "")
                .orderType(order.getOrderType())
                .orderDate(order.getOrderDate())
                .orderItems(order.getOrderItems())
                .subtotal(order.getSubtotal())
                .discount(order.getDiscount())
                .tax(order.getTax())
                .totalAmount(order.getTotalAmount())
                .paidAmount(order.getPaidAmount())
                .pendingAmount(order.getPendingAmount())
                .paymentStatus(order.getPaymentStatus())
                .orderStatus(order.getOrderStatus())
                .fulfillmentMode(order.getFulfillmentMode())
                .statusHistory(order.getStatusHistory())
                .paymentMethod(order.getPaymentMethod())
                .paymentReference(order.getPaymentReference())
                .readyAt(order.getReadyAt())
                .deliveredAt(order.getDeliveredAt())
                .notes(order.getNotes())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
