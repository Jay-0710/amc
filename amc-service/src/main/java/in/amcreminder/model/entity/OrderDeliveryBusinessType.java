package in.amcreminder.model.entity;

import in.amcreminder.enums.FulfillmentMode;
import in.amcreminder.lib.mongo.model.BaseMongoEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

@Document(collection = "order_delivery_business_types")
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDeliveryBusinessType extends BaseMongoEntity {

    @Indexed(unique = true)
    private String code;

    private String displayName;
    private String description;

    @Builder.Default
    private FulfillmentMode defaultFulfillmentMode = FulfillmentMode.DELIVERY;

    @Builder.Default
    private List<FulfillmentMode> supportedFulfillmentModes = List.of(FulfillmentMode.DELIVERY, FulfillmentMode.CUSTOMER_COLLECTION);

    @Builder.Default
    private boolean supportsReturnableContainers = false;

    @Builder.Default
    private boolean supportsRecurringSubscription = false;

    @Builder.Default
    private boolean active = true;
}
