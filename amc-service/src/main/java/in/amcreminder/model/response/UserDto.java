package in.amcreminder.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.UserProfileState;
import in.amcreminder.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserDto {
    private String id;
    private String email;
    private String companyId;
    private String firstName;
    private String lastName;
    private String fullName;
    private String phone;
    private UserRole role;
    private UserProfileState profileState;
    private boolean active;
    private Set<String> permissions;
    private Date createdAt;
    private Date updatedAt;
}
