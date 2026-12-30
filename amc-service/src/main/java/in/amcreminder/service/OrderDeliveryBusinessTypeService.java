package in.amcreminder.service;

import in.amcreminder.enums.FulfillmentMode;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.OrderDeliveryBusinessType;
import in.amcreminder.repository.OrderDeliveryBusinessTypeDao;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderDeliveryBusinessTypeService {

    private final OrderDeliveryBusinessTypeDao businessTypeDao;

    @PostConstruct
    public void seedStandardBusinessTypes() {
        seedType("LAUNDRY", "Laundry & Dry Cleaning", "Walk-in counter garment laundry, steam pressing and dry cleaning",
                FulfillmentMode.CUSTOMER_COLLECTION, false, false);

        seedType("WATER_DELIVERY", "Water Delivery", "20L jar delivery, recurring daily/weekly schedules and empty bottle tracking",
                FulfillmentMode.DELIVERY, true, true);

        seedType("MILK_DELIVERY", "Milk Delivery", "Daily morning dairy delivery and glass bottle return tracking",
                FulfillmentMode.DELIVERY, true, true);

        seedType("TIFFIN_DELIVERY", "Tiffin & Meal Delivery", "Home-cooked meal boxes and recurring lunch/dinner subscription runs",
                FulfillmentMode.DELIVERY, true, true);

        seedType("NEWSPAPER_DELIVERY", "Newspaper Delivery", "Morning newspaper & periodical recurring distribution",
                FulfillmentMode.DELIVERY, false, true);

        seedType("GROCERY_DELIVERY", "Grocery Delivery", "Neighborhood grocery store on-demand and scheduled deliveries",
                FulfillmentMode.DELIVERY, false, false);

        seedType("OTHER", "General Order & Delivery", "Standard product order fulfillment and custom deliveries",
                FulfillmentMode.DELIVERY, false, false);
    }

    private void seedType(String code, String displayName, String description,
                           FulfillmentMode defaultMode, boolean returnable, boolean subscription) {
        if (businessTypeDao.findByCode(code) == null) {
            UserInfo system = new UserInfo("system", "system", "System Bootstrap");
            OrderDeliveryBusinessType bType = OrderDeliveryBusinessType.builder()
                    .code(code)
                    .displayName(displayName)
                    .description(description)
                    .defaultFulfillmentMode(defaultMode)
                    .supportsReturnableContainers(returnable)
                    .supportsRecurringSubscription(subscription)
                    .active(true)
                    .build();
            businessTypeDao.insert(bType, system);
            log.info("Seeded Order & Delivery business type: {}", code);
        }
    }

    public List<OrderDeliveryBusinessType> getActiveBusinessTypes() {
        return businessTypeDao.findAllActive();
    }

    public OrderDeliveryBusinessType getByCode(String code) {
        return businessTypeDao.findByCode(code);
    }

    public OrderDeliveryBusinessType createBusinessType(String code, String displayName, String description,
                                                        FulfillmentMode defaultMode, boolean supportsReturnable,
                                                        boolean supportsSubscription, UserInfo user) {
        String upperCode = code.toUpperCase().trim().replace(" ", "_");
        if (businessTypeDao.findByCode(upperCode) != null) {
            throw new IllegalArgumentException("Business type code already exists: " + upperCode);
        }
        OrderDeliveryBusinessType bType = OrderDeliveryBusinessType.builder()
                .code(upperCode)
                .displayName(displayName)
                .description(description)
                .defaultFulfillmentMode(defaultMode != null ? defaultMode : FulfillmentMode.DELIVERY)
                .supportsReturnableContainers(supportsReturnable)
                .supportsRecurringSubscription(supportsSubscription)
                .active(true)
                .build();
        return businessTypeDao.insert(bType, user);
    }
}
