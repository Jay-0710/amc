package in.amcreminder.model.request;

import in.amcreminder.enums.CustomerStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UpdateCustomerRequest {
    private String name;
    private String phone;
    private String alternatePhone;
    private String email;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String notes;
    private CustomerStatus status;
    private Boolean whatsAppConsented;
}
