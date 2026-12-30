package in.amcreminder.model.entity;

import in.amcreminder.lib.mongo.model.BaseMongoEntity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import in.amcreminder.enums.UserProfileState;
import in.amcreminder.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.HashSet;
import java.util.Set;

@Document(collection = "user")
@CompoundIndexes({
        @CompoundIndex(name = "user_company_role_idx", def = "{'companyId': 1, 'role': 1, 'profileState': 1}")
})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseMongoEntity {

    @Indexed(unique = true)
    private String email;

    @JsonIgnore
    private String password;

    @Indexed
    private String companyId;

    private String firstName;
    private String lastName;
    private String phone;

    @Builder.Default
    private UserRole role = UserRole.ADMIN;

    @Builder.Default
    private UserProfileState profileState = UserProfileState.ACTIVE;

    @Builder.Default
    private boolean active = true;

    @Builder.Default
    private Set<String> permissions = new HashSet<>();

    public String getFullName() {
        if (firstName == null) return "";
        return lastName != null && !lastName.isBlank() ? firstName + " " + lastName : firstName;
    }

    public boolean hasPermission(String permission) {
        if (role == UserRole.SUPER_ADMIN || role == UserRole.ADMIN || role == UserRole.OWNER) {
            return true;
        }
        return permissions != null && permissions.contains(permission);
    }
}
