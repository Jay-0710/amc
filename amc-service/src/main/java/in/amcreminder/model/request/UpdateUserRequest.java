package in.amcreminder.model.request;

import in.amcreminder.enums.UserRole;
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
public class UpdateUserRequest {
    private String firstName;
    private String lastName;
    private String phone;
    private UserRole role;
    private Boolean active;
}
