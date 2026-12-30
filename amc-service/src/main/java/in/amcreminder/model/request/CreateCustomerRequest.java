package in.amcreminder.model.request;

import jakarta.validation.constraints.NotBlank;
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
public class CreateCustomerRequest {

    @NotBlank(message = "Customer name is required")
    private String name;

    @NotBlank(message = "Phone number is required")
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
    private boolean whatsAppConsented = true;
}
