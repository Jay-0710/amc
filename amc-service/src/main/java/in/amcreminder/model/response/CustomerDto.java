package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.CustomerStatus;
import in.amcreminder.model.common.WhatsAppConsentInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerDto {
    private String id;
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
    private CustomerStatus status;
    private WhatsAppConsentInfo whatsAppConsent;
    private Date createdAt;
    private Date updatedAt;
}
