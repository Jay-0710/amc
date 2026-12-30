package in.amcreminder.model.entity;

import in.amcreminder.enums.DeliveryFrequency;
import in.amcreminder.lib.mongo.model.BaseMongoEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Document(collection = "order_subscriptions")
@CompoundIndexes({
        @CompoundIndex(name = "subscription_company_customer_idx", def = "{'companyId': 1, 'customerId': 1}"),
        @CompoundIndex(name = "subscription_company_btype_idx", def = "{'companyId': 1, 'businessTypeCode': 1, 'status': 1}"),
        @CompoundIndex(name = "subscription_company_status_idx", def = "{'companyId': 1, 'status': 1}")
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderSubscription extends BaseMongoEntity {
    private String companyId;
    private String customerId;

    @Builder.Default
    private String businessTypeCode = "WATER_DELIVERY";

    private String productId;
    private String productName;

    @Builder.Default
    private BigDecimal quantity = BigDecimal.ONE;

    @Builder.Default
    private BigDecimal unitPrice = BigDecimal.ZERO;

    @Builder.Default
    private DeliveryFrequency frequency = DeliveryFrequency.DAILY;

    @Builder.Default
    private Set<String> selectedDays = new HashSet<>();

    private Date startDate;
    private Date endDate;
    private String deliveryAddress;
    private String assignedUserId;

    @Builder.Default
    private String status = "ACTIVE";

    private String notes;
}
