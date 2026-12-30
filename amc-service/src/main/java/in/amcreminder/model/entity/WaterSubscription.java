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

@Document(collection = "water_subscription")
@CompoundIndexes({
        @CompoundIndex(name = "ws_company_customer_idx", def = "{'companyId': 1, 'customerId': 1}"),
        @CompoundIndex(name = "ws_company_status_idx", def = "{'companyId': 1, 'active': 1}"),
        @CompoundIndex(name = "ws_company_subnumber_uidx", def = "{'companyId': 1, 'subscriptionNumber': 1}", unique = true)
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WaterSubscription extends BaseMongoEntity {
    private String companyId;
    private String subscriptionNumber;
    private String customerId;
    private String productId;
    private String productName;

    @Builder.Default
    private int quantity = 1;

    @Builder.Default
    private BigDecimal unitPrice = BigDecimal.valueOf(30);

    @Builder.Default
    private DeliveryFrequency frequency = DeliveryFrequency.DAILY;

    @Builder.Default
    private Set<String> selectedDays = new HashSet<>();

    private Date startDate;
    private Date endDate;

    @Builder.Default
    private String subscriptionStatus = "ACTIVE";

    private String deliveryAddress;
    private String assignedUserId;
    private String assignedUserName;
    private String notes;

    @Builder.Default
    private boolean active = true;
}
