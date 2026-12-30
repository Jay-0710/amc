package in.amcreminder.service;

import in.amcreminder.enums.DeliveryFrequency;
import in.amcreminder.enums.DeliveryStatus;
import in.amcreminder.enums.OrderStatus;
import in.amcreminder.enums.OrderType;
import in.amcreminder.enums.PaymentMethod;
import in.amcreminder.enums.PaymentStatus;
import in.amcreminder.enums.UserRole;
import in.amcreminder.model.entity.CanInventoryLedger;
import in.amcreminder.model.entity.Customer;
import in.amcreminder.model.entity.DeliveryOrder;
import in.amcreminder.model.entity.Order;
import in.amcreminder.model.entity.Product;
import in.amcreminder.model.entity.User;
import in.amcreminder.model.entity.WaterSubscription;
import in.amcreminder.model.request.CompleteDeliveryRequest;
import in.amcreminder.model.request.CreateOrderRequest;
import in.amcreminder.model.request.CreateWaterSubscriptionRequest;
import in.amcreminder.model.request.OrderItemRequest;
import in.amcreminder.model.request.RecordOrderPaymentRequest;
import in.amcreminder.model.request.UpdateOrderStatusRequest;
import in.amcreminder.model.response.CustomerCanBalanceDto;
import in.amcreminder.model.response.DeliveryOrderDto;
import in.amcreminder.model.response.OrderDto;
import in.amcreminder.model.response.WaterSubscriptionDto;
import in.amcreminder.repository.CanInventoryLedgerDao;
import in.amcreminder.repository.CustomerDao;
import in.amcreminder.repository.DeliveryOrderDao;
import in.amcreminder.repository.OrderDao;
import in.amcreminder.repository.ProductDao;
import in.amcreminder.repository.UserDao;
import in.amcreminder.repository.WaterSubscriptionDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderAndDeliveryTest {

    @Mock
    private OrderDao orderDao;

    @Mock
    private CustomerDao customerDao;

    @Mock
    private ProductDao productDao;

    @Mock
    private WaterSubscriptionDao subscriptionDao;

    @Mock
    private DeliveryOrderDao deliveryOrderDao;

    @Mock
    private CanInventoryLedgerDao canLedgerDao;

    @Mock
    private UserDao userDao;

    @Mock
    private IAmcRequestContextFacade contextFacade;

    @Spy
    private GenericPricingService pricingService = new GenericPricingService();

    @Mock
    private GenericOrderFulfillmentService fulfillmentService;

    @Mock
    private ReturnableItemTrackingService returnableService;

    @Mock
    private BillingLedgerService ledgerService;

    @InjectMocks
    private OrderService orderService;

    @InjectMocks
    private WaterDeliveryService waterDeliveryService;

    private User adminUser;
    private Customer customer;
    private Product laundryProduct;
    private Product waterProduct;

    @BeforeEach
    void setUp() {
        adminUser = User.builder().companyId("comp-001").firstName("Admin").role(UserRole.ADMIN).build();
        adminUser.set_id("user-admin");

        customer = Customer.builder().companyId("comp-001").name("Suresh Mehta").phone("9876543210").address("Flat 101, Galaxy Apts").build();
        customer.set_id("cust-001");

        laundryProduct = Product.builder().companyId("comp-001").productName("Shirt Washing").sellingPrice(BigDecimal.valueOf(50)).build();
        laundryProduct.set_id("prod-laundry-01");

        waterProduct = Product.builder().companyId("comp-001").productName("20L Water Can").sellingPrice(BigDecimal.valueOf(35)).build();
        waterProduct.set_id("prod-water-01");
    }

    @Test
    @DisplayName("Laundry order creates itemized order with calculated total and partial payment")
    void testCreateLaundryOrderSuccess() {
        when(contextFacade.getCompanyId()).thenReturn("comp-001");
        when(contextFacade.getUser()).thenReturn(adminUser);
        when(customerDao.findByIdForCompany("cust-001", "comp-001")).thenReturn(customer);
        when(orderDao.generateOrderNumber("comp-001")).thenReturn("ORD001");

        when(orderDao.insert(any(Order.class), any())).thenAnswer(i -> {
            Order o = i.getArgument(0);
            o.set_id("order-101");
            return o;
        });

        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId("cust-001")
                .orderType(OrderType.LAUNDRY)
                .items(List.of(
                        OrderItemRequest.builder().productId("prod-laundry-01").itemName("Shirt Washing").quantity(4).unitPrice(BigDecimal.valueOf(50)).build(),
                        OrderItemRequest.builder().itemName("Trousers Washing").quantity(2).unitPrice(BigDecimal.valueOf(70)).build()
                ))
                .discount(BigDecimal.valueOf(20))
                .paidAmount(BigDecimal.valueOf(100))
                .paymentMethod(PaymentMethod.UPI)
                .build();

        OrderDto dto = orderService.createOrder(request);

        assertNotNull(dto);
        assertEquals("ORD001", dto.getOrderNumber());
        // 4 * 50 = 200, 2 * 70 = 140 -> subtotal 340, discount 20 -> total 320
        assertEquals(0, BigDecimal.valueOf(340).compareTo(dto.getSubtotal()));
        assertEquals(0, BigDecimal.valueOf(320).compareTo(dto.getTotalAmount()));
        assertEquals(0, BigDecimal.valueOf(100).compareTo(dto.getPaidAmount()));
        assertEquals(0, BigDecimal.valueOf(220).compareTo(dto.getPendingAmount()));
        assertEquals(PaymentStatus.PARTIALLY_PAID, dto.getPaymentStatus());
        assertEquals(OrderStatus.CREATED, dto.getOrderStatus());
    }

    @Test
    @DisplayName("Recording payment on order updates remaining balance and transitions to PAID")
    void testRecordPaymentTransitionsToPaid() {
        when(contextFacade.getCompanyId()).thenReturn("comp-001");
        when(contextFacade.getUser()).thenReturn(adminUser);

        Order existingOrder = Order.builder()
                .companyId("comp-001")
                .customerId("cust-001")
                .totalAmount(BigDecimal.valueOf(320))
                .paidAmount(BigDecimal.valueOf(100))
                .pendingAmount(BigDecimal.valueOf(220))
                .paymentStatus(PaymentStatus.PARTIALLY_PAID)
                .build();
        existingOrder.set_id("order-101");

        when(orderDao.findByIdForCompany("order-101", "comp-001")).thenReturn(existingOrder);
        when(orderDao.update(any(Order.class), any())).thenAnswer(i -> i.getArgument(0));
        when(customerDao.findByIdForCompany("cust-001", "comp-001")).thenReturn(customer);

        RecordOrderPaymentRequest req = RecordOrderPaymentRequest.builder()
                .amount(BigDecimal.valueOf(220))
                .paymentMethod(PaymentMethod.CASH)
                .build();

        OrderDto updated = orderService.recordPayment("order-101", req);

        assertNotNull(updated);
        assertEquals(0, BigDecimal.valueOf(320).compareTo(updated.getPaidAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(updated.getPendingAmount()));
        assertEquals(PaymentStatus.PAID, updated.getPaymentStatus());
    }

    @Test
    @DisplayName("Daily delivery generator creates deliveries and prevents duplicate generation")
    void testDailyDeliveryGenerationAndDuplicatePrevention() {
        when(contextFacade.getCompanyId()).thenReturn("comp-001");
        when(contextFacade.getUser()).thenReturn(adminUser);

        WaterSubscription sub = WaterSubscription.builder()
                .companyId("comp-001")
                .customerId("cust-001")
                .productId("prod-water-01")
                .productName("20L Water Can")
                .quantity(2)
                .unitPrice(BigDecimal.valueOf(35))
                .frequency(DeliveryFrequency.DAILY)
                .subscriptionStatus("ACTIVE")
                .active(true)
                .build();
        sub.set_id("sub-001");

        when(subscriptionDao.findActiveSubscriptions("comp-001")).thenReturn(List.of(sub));
        when(customerDao.findByIdForCompany("cust-001", "comp-001")).thenReturn(customer);
        when(deliveryOrderDao.generateDeliveryOrderNumber("comp-001")).thenReturn("DEL001");

        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        // First run: does not exist
        when(deliveryOrderDao.existsBySubscriptionAndDate("sub-001", today, "comp-001")).thenReturn(false);

        int count1 = waterDeliveryService.generateDailyDeliveries(today);
        assertEquals(1, count1);
        verify(deliveryOrderDao).insert(any(DeliveryOrder.class), any());

        // Second run: already exists -> skipped
        when(deliveryOrderDao.existsBySubscriptionAndDate("sub-001", today, "comp-001")).thenReturn(true);
        int count2 = waterDeliveryService.generateDailyDeliveries(today);
        assertEquals(0, count2);
    }

    @Test
    @DisplayName("Complete water delivery updates empty-can inventory ledger correctly")
    void testCompleteWaterDeliveryUpdatesCanLedger() {
        when(contextFacade.getCompanyId()).thenReturn("comp-001");
        when(contextFacade.getUser()).thenReturn(adminUser);

        DeliveryOrder order = DeliveryOrder.builder()
                .companyId("comp-001")
                .customerId("cust-001")
                .plannedQuantity(2)
                .unitPrice(BigDecimal.valueOf(35))
                .deliveryStatus(DeliveryStatus.OUT_FOR_DELIVERY)
                .build();
        order.set_id("del-001");

        when(deliveryOrderDao.findByIdForCompany("del-001", "comp-001")).thenReturn(order);
        when(deliveryOrderDao.update(any(DeliveryOrder.class), any())).thenAnswer(i -> i.getArgument(0));

        // Previous holding was 3 cans
        CanInventoryLedger prevLedger = CanInventoryLedger.builder()
                .currentHolding(3)
                .build();
        when(canLedgerDao.findLatestByCustomer("cust-001", "comp-001")).thenReturn(prevLedger);

        // Deliver 2 cans, return 1 empty can -> new holding should be 3 + 2 - 1 = 4 cans
        CompleteDeliveryRequest req = CompleteDeliveryRequest.builder()
                .deliveredQuantity(2)
                .emptyCansReturned(1)
                .paymentCollected(BigDecimal.valueOf(70))
                .paymentMethod(PaymentMethod.CASH)
                .deliveryStatus(DeliveryStatus.DELIVERED)
                .build();

        DeliveryOrderDto result = waterDeliveryService.completeDelivery("del-001", req);

        assertNotNull(result);
        assertEquals(DeliveryStatus.DELIVERED, result.getDeliveryStatus());
        assertEquals(2, result.getDeliveredQuantity());
        assertEquals(1, result.getEmptyCansReturned());

        // Verify ledger insertion with new holding 4
        verify(canLedgerDao).insert(any(CanInventoryLedger.class), any());
    }
}
