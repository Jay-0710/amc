package in.amcreminder.util;

import in.amcreminder.model.entity.User;
import in.amcreminder.model.response.UserDto;

public class UserDtoMapper {

    public static UserDto fromUser(User user) {
        if (user == null) return null;
        return UserDto.builder()
                .id(user.get_id())
                .email(user.getEmail())
                .companyId(user.getCompanyId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .role(user.getRole())
                .profileState(user.getProfileState())
                .active(user.isActive())
                .permissions(user.getPermissions())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
