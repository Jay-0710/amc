package in.amcreminder.service;

import in.amcreminder.enums.DeliveryFrequency;
import in.amcreminder.enums.DeliveryStatus;
import in.amcreminder.lib.exception.model.AmcException;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.CanInventoryLedger;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.DeliveryOrder;
import in.amcreminder.model.entity.Product;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.entity.WaterSubscription;
import in.amcreminder.model.request.AssignDeliveryRequest;
import in.amcreminder.model.request.CompleteDeliveryRequest;
import in.amcreminder.model.request.CreateWaterSubscriptionRequest;
import in.amcreminder.model.response.CustomerCanBalanceDto;
import in.amcreminder.model.response.DeliveryOrderDto;
import in.amcreminder.model.response.PaginatedResponse;
import in.amcreminder.model.response.WaterSubscriptionDto;
import in.amcreminder.repository.CanInventoryLedgerDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.DeliveryOrderDao;
import in.amcreminder.repository.ProductDao;
import in.amcreminder.repository.UserDao;
import in.amcreminder.repository.WaterSubscriptionDao;
import in.amcreminder.util.PaginatedResponseUtil;
import in.amcreminder.util.UserInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WaterDeliveryService {

    private final WaterSubscriptionDao subscriptionDao;
    private final DeliveryOrderDao deliveryOrderDao;
    private final CanInventoryLedgerDao canLedgerDao;
    private final CustomerDao customerDao;
    private final ProductDao productDao;
    private final UserDao userDao;
    private final IAmcRequestContextFacade contextFacade;

    public WaterSubscriptionDto createSubscription(CreateWaterSubscriptionRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        Customer customer = customerDao.findByIdForCompany(request.getCustomerId(), companyId);
        if (customer == null) {
            throw AmcException.notFound("Customer not found in your company: " + request.getCustomerId());
        }

        Product product = productDao.findByIdForCompany(request.getProductId(), companyId);
        if (product == null) {
            throw AmcException.notFound("Product not found in your company: " + request.getProductId());
        }

        String assignedUserName = null;
        if (StringUtils.isNotBlank(request.getAssignedUserId())) {
            User emp = userDao.findEmployeeByIdForCompany(request.getAssignedUserId(), companyId);
            if (emp != null) {
                assignedUserName = emp.getFullName();
            }
        }

        String subNumber = subscriptionDao.generateSubscriptionNumber(companyId);

        WaterSubscription sub = WaterSubscription.builder()
                .companyId(companyId)
                .subscriptionNumber(subNumber)
                .customerId(customer.get_id())
                .productId(product.get_id())
                .productName(product.getProductName())
                .quantity(request.getQuantity() > 0 ? request.getQuantity() : 1)
                .unitPrice(request.getUnitPrice())
                .frequency(request.getFrequency() != null ? request.getFrequency() : DeliveryFrequency.DAILY)
                .selectedDays(request.getSelectedDays() != null ? new HashSet<>(request.getSelectedDays()) : new HashSet<>())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .subscriptionStatus("ACTIVE")
                .deliveryAddress(StringUtils.isNotBlank(request.getDeliveryAddress()) ? request.getDeliveryAddress() : customer.getAddress())
                .assignedUserId(request.getAssignedUserId())
                .assignedUserName(assignedUserName)
                .notes(request.getNotes())
                .active(true)
                .build();

        sub = subscriptionDao.insert(sub, userInfo);
        log.info("Water subscription created: id={}, subNumber={}, companyId={}", sub.get_id(), sub.getSubscriptionNumber(), companyId);
        return mapToSubscriptionDto(sub, customer);
    }

    public List<WaterSubscriptionDto> listSubscriptions() {
        String companyId = contextFacade.getCompanyId();
        return subscriptionDao.findActiveSubscriptions(companyId).stream()
                .map(this::mapToSubscriptionDto)
                .collect(Collectors.toList());
    }

    public WaterSubscriptionDto getSubscriptionById(String id) {
        String companyId = contextFacade.getCompanyId();
        WaterSubscription sub = subscriptionDao.findByIdForCompany(id, companyId);
        if (sub == null) {
            throw AmcException.notFound("Water subscription not found: " + id);
        }
        return mapToSubscriptionDto(sub);
    }

    public WaterSubscriptionDto updateSubscriptionStatus(String id, String status) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        WaterSubscription sub = subscriptionDao.findByIdForCompany(id, companyId);
        if (sub == null) {
            throw AmcException.notFound("Water subscription not found: " + id);
        }

        sub.setSubscriptionStatus(status.toUpperCase());
        if ("CANCELLED".equalsIgnoreCase(status)) {
            sub.setActive(false);
        }
        sub = subscriptionDao.update(sub, UserInfoFactory.create(currentUser));
        return mapToSubscriptionDto(sub);
    }

    public int generateDailyDeliveries(String targetDateString) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        LocalDate targetDate = StringUtils.isNotBlank(targetDateString) ? LocalDate.parse(targetDateString) : LocalDate.now();
        String dateStr = targetDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
        DayOfWeek dow = targetDate.getDayOfWeek();

        List<WaterSubscription> activeSubs = subscriptionDao.findActiveSubscriptions(companyId);
        int generatedCount = 0;

        for (WaterSubscription sub : activeSubs) {
            boolean shouldDeliver = shouldDeliverOnDate(sub, targetDate, dow);
            if (!shouldDeliver) {
                continue;
            }

            // Check if already generated for this subscription and date
            if (deliveryOrderDao.existsBySubscriptionAndDate(sub.get_id(), dateStr, companyId)) {
                continue;
            }

            Customer customer = customerDao.findByIdForCompany(sub.getCustomerId(), companyId);
            String custName = customer != null ? customer.getName() : "Customer";
            String custPhone = customer != null ? customer.getPhone() : "";
            String address = StringUtils.isNotBlank(sub.getDeliveryAddress()) ? sub.getDeliveryAddress() : (customer != null ? customer.getAddress() : "");

            BigDecimal lineTotal = sub.getUnitPrice().multiply(BigDecimal.valueOf(sub.getQuantity()));
            String delNumber = deliveryOrderDao.generateDeliveryOrderNumber(companyId);

            DeliveryStatus initialStatus = StringUtils.isNotBlank(sub.getAssignedUserId()) ? DeliveryStatus.ASSIGNED : DeliveryStatus.PENDING;

            DeliveryOrder order = DeliveryOrder.builder()
                    .companyId(companyId)
                    .deliveryOrderNumber(delNumber)
                    .subscriptionId(sub.get_id())
                    .deliveryDate(dateStr)
                    .customerId(sub.getCustomerId())
                    .customerName(custName)
                    .customerPhone(custPhone)
                    .deliveryAddress(address)
                    .productId(sub.getProductId())
                    .productName(sub.getProductName())
                    .plannedQuantity(sub.getQuantity())
                    .deliveredQuantity(0)
                    .emptyCansReturned(0)
                    .unitPrice(sub.getUnitPrice())
                    .totalAmount(lineTotal)
                    .paymentCollected(BigDecimal.ZERO)
                    .deliveryStatus(initialStatus)
                    .assignedUserId(sub.getAssignedUserId())
                    .assignedUserName(sub.getAssignedUserName())
                    .build();

            deliveryOrderDao.insert(order, userInfo);
            generatedCount++;
        }

        log.info("Generated {} delivery orders for date {} in company {}", generatedCount, dateStr, companyId);
        return generatedCount;
    }

    private boolean shouldDeliverOnDate(WaterSubscription sub, LocalDate date, DayOfWeek dow) {
        if (sub.getFrequency() == DeliveryFrequency.DAILY) {
            return true;
        } else if (sub.getFrequency() == DeliveryFrequency.ALTERNATE_DAYS) {
            long daysBetween = ChronoUnit.DAYS.between(LocalDate.of(2026, 1, 1), date);
            return (daysBetween % 2) == 0;
        } else if (sub.getFrequency() == DeliveryFrequency.WEEKLY_CUSTOM) {
            return sub.getSelectedDays() != null && sub.getSelectedDays().contains(dow.name());
        }
        return true;
    }

    public PaginatedResponse<DeliveryOrderDto> searchDeliveries(String deliveryDate, DeliveryStatus status,
                                                                String customerId, String assignedUserId,
                                                                int page, int size) {
        String companyId = contextFacade.getCompanyId();
        List<DeliveryOrder> list = deliveryOrderDao.searchDeliveries(companyId, deliveryDate, status, customerId, assignedUserId, page, size);
        long total = deliveryOrderDao.countSearchDeliveries(companyId, deliveryDate, status, customerId, assignedUserId);

        List<DeliveryOrderDto> dtos = list.stream().map(this::mapToDeliveryDto).collect(Collectors.toList());
        return PaginatedResponseUtil.getPaginatedResponse(dtos, page, total);
    }

    public DeliveryOrderDto getDeliveryById(String id) {
        String companyId = contextFacade.getCompanyId();
        DeliveryOrder order = deliveryOrderDao.findByIdForCompany(id, companyId);
        if (order == null) {
            throw AmcException.notFound("Delivery order not found: " + id);
        }
        return mapToDeliveryDto(order);
    }

    public DeliveryOrderDto assignDelivery(String id, AssignDeliveryRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        DeliveryOrder order = deliveryOrderDao.findByIdForCompany(id, companyId);
        if (order == null) {
            throw AmcException.notFound("Delivery order not found: " + id);
        }

        User employee = userDao.findEmployeeByIdForCompany(request.getAssignedUserId(), companyId);
        if (employee == null) {
            throw AmcException.notFound("Employee not found in your company: " + request.getAssignedUserId());
        }

        order.setAssignedUserId(employee.get_id());
        order.setAssignedUserName(employee.getFullName());
        if (order.getDeliveryStatus() == DeliveryStatus.PENDING) {
            order.setDeliveryStatus(DeliveryStatus.ASSIGNED);
        }

        order = deliveryOrderDao.update(order, UserInfoFactory.create(currentUser));
        return mapToDeliveryDto(order);
    }

    public DeliveryOrderDto updateDeliveryStatus(String id, DeliveryStatus status) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();

        DeliveryOrder order = deliveryOrderDao.findByIdForCompany(id, companyId);
        if (order == null) {
            throw AmcException.notFound("Delivery order not found: " + id);
        }

        order.setDeliveryStatus(status);
        if (status == DeliveryStatus.DELIVERED) {
            order.setCompletedAt(new Date());
            if (order.getDeliveredQuantity() == 0) {
                order.setDeliveredQuantity(order.getPlannedQuantity());
            }
        }

        order = deliveryOrderDao.update(order, UserInfoFactory.create(currentUser));
        return mapToDeliveryDto(order);
    }

    public DeliveryOrderDto completeDelivery(String id, CompleteDeliveryRequest request) {
        String companyId = contextFacade.getCompanyId();
        User currentUser = contextFacade.getUser();
        UserInfo userInfo = UserInfoFactory.create(currentUser);

        DeliveryOrder order = deliveryOrderDao.findByIdForCompany(id, companyId);
        if (order == null) {
            throw AmcException.notFound("Delivery order not found: " + id);
        }

        if (request.getDeliveryStatus() == DeliveryStatus.FAILED) {
            order.setDeliveryStatus(DeliveryStatus.FAILED);
            order.setFailureReason(request.getFailureReason());
            order.setDeliveryNotes(request.getNotes());
            order = deliveryOrderDao.update(order, userInfo);
            return mapToDeliveryDto(order);
        }

        int deliveredQty = request.getDeliveredQuantity() > 0 ? request.getDeliveredQuantity() : order.getPlannedQuantity();
        int emptyCans = request.getEmptyCansReturned();
        BigDecimal totalAmount = order.getUnitPrice().multiply(BigDecimal.valueOf(deliveredQty));
        BigDecimal payment = request.getPaymentCollected() != null ? request.getPaymentCollected() : BigDecimal.ZERO;

        order.setDeliveredQuantity(deliveredQty);
        order.setEmptyCansReturned(emptyCans);
        order.setTotalAmount(totalAmount);
        order.setPaymentCollected(payment);
        if (request.getPaymentMethod() != null) {
            order.setPaymentMethod(request.getPaymentMethod());
        }
        order.setDeliveryStatus(DeliveryStatus.DELIVERED);
        order.setCompletedAt(new Date());
        if (request.getNotes() != null) {
            order.setDeliveryNotes(request.getNotes());
        }

        order = deliveryOrderDao.update(order, userInfo);

        // Update Empty-Can Ledger for the Customer
        CanInventoryLedger latest = canLedgerDao.findLatestByCustomer(order.getCustomerId(), companyId);
        int currentHolding = (latest != null ? latest.getCurrentHolding() : 0) + deliveredQty - emptyCans;
        if (currentHolding < 0) currentHolding = 0;

        CanInventoryLedger ledgerEntry = CanInventoryLedger.builder()
                .companyId(companyId)
                .customerId(order.getCustomerId())
                .deliveryOrderId(order.get_id())
                .cansDelivered(deliveredQty)
                .cansCollected(emptyCans)
                .currentHolding(currentHolding)
                .transactionDate(new Date())
                .notes("Delivery " + order.getDeliveryOrderNumber())
                .build();

        canLedgerDao.insert(ledgerEntry, userInfo);
        log.info("Can ledger updated for customer {}: +{} delivered, -{} returned, new holding={}",
                order.getCustomerId(), deliveredQty, emptyCans, currentHolding);

        return mapToDeliveryDto(order);
    }

    public CustomerCanBalanceDto getCustomerCanBalance(String customerId) {
        String companyId = contextFacade.getCompanyId();
        Customer customer = customerDao.findByIdForCompany(customerId, companyId);
        if (customer == null) {
            throw AmcException.notFound("Customer not found: " + customerId);
        }

        CanInventoryLedger latest = canLedgerDao.findLatestByCustomer(customerId, companyId);
        int holding = latest != null ? latest.getCurrentHolding() : 0;
        Date lastDate = latest != null ? latest.getTransactionDate() : null;

        return CustomerCanBalanceDto.builder()
                .customerId(customerId)
                .customerName(customer.getName())
                .currentHolding(holding)
                .lastTransactionDate(lastDate)
                .build();
    }

    private WaterSubscriptionDto mapToSubscriptionDto(WaterSubscription sub) {
        Customer customer = customerDao.findByIdForCompany(sub.getCustomerId(), sub.getCompanyId());
        return mapToSubscriptionDto(sub, customer);
    }

    private WaterSubscriptionDto mapToSubscriptionDto(WaterSubscription sub, Customer customer) {
        return WaterSubscriptionDto.builder()
                .id(sub.get_id())
                .companyId(sub.getCompanyId())
                .subscriptionNumber(sub.getSubscriptionNumber())
                .customerId(sub.getCustomerId())
                .customerName(customer != null ? customer.getName() : "Unknown")
                .customerPhone(customer != null ? customer.getPhone() : "")
                .productId(sub.getProductId())
                .productName(sub.getProductName())
                .quantity(sub.getQuantity())
                .unitPrice(sub.getUnitPrice())
                .frequency(sub.getFrequency())
                .selectedDays(sub.getSelectedDays())
                .startDate(sub.getStartDate())
                .endDate(sub.getEndDate())
                .subscriptionStatus(sub.getSubscriptionStatus())
                .deliveryAddress(sub.getDeliveryAddress())
                .assignedUserId(sub.getAssignedUserId())
                .assignedUserName(sub.getAssignedUserName())
                .notes(sub.getNotes())
                .active(sub.isActive())
                .createdAt(sub.getCreatedAt())
                .updatedAt(sub.getUpdatedAt())
                .build();
    }

    private DeliveryOrderDto mapToDeliveryDto(DeliveryOrder order) {
        return DeliveryOrderDto.builder()
                .id(order.get_id())
                .companyId(order.getCompanyId())
                .deliveryOrderNumber(order.getDeliveryOrderNumber())
                .subscriptionId(order.getSubscriptionId())
                .deliveryDate(order.getDeliveryDate())
                .customerId(order.getCustomerId())
                .customerName(order.getCustomerName())
                .customerPhone(order.getCustomerPhone())
                .deliveryAddress(order.getDeliveryAddress())
                .productId(order.getProductId())
                .productName(order.getProductName())
                .plannedQuantity(order.getPlannedQuantity())
                .deliveredQuantity(order.getDeliveredQuantity())
                .emptyCansReturned(order.getEmptyCansReturned())
                .unitPrice(order.getUnitPrice())
                .totalAmount(order.getTotalAmount())
                .paymentCollected(order.getPaymentCollected())
                .paymentMethod(order.getPaymentMethod())
                .deliveryStatus(order.getDeliveryStatus())
                .assignedUserId(order.getAssignedUserId())
                .assignedUserName(order.getAssignedUserName())
                .failureReason(order.getFailureReason())
                .deliveryNotes(order.getDeliveryNotes())
                .completedAt(order.getCompletedAt())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
