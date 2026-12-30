package in.amcreminder.model.entity;

import in.amcreminder.lib.mongo.model.BaseMongoEntity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.CustomerStatus;
import in.amcreminder.model.common.WhatsAppConsentInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "customer")
@CompoundIndexes({
        @CompoundIndex(name = "customer_company_phone_idx", def = "{'companyId': 1, 'phone': 1}"),
        @CompoundIndex(name = "customer_company_name_idx", def = "{'companyId': 1, 'name': 1}"),
        @CompoundIndex(name = "customer_company_code_uidx", def = "{'companyId': 1, 'customerCode': 1}", unique = true)
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer extends BaseMongoEntity {
    private String companyId;
    private String customerCode;
    private String name;
    private String phone;
    private String alternatePhone;
    private String email;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String notes;
    private String source;

    @Builder.Default
    private CustomerStatus status = CustomerStatus.ACTIVE;

    @Builder.Default
    private WhatsAppConsentInfo whatsAppConsent = new WhatsAppConsentInfo();
}
