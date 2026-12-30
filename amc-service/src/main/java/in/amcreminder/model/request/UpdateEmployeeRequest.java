package in.amcreminder.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEmployeeRequest {

    @NotBlank(message = "First name is mandatory")
    private String firstName;

    private String lastName;

    @Size(min = 10, max = 15, message = "Phone must be between 10 and 15 digits")
    private String phone;

    private Boolean active;

    private Set<String> permissions;

    private String password;
}
