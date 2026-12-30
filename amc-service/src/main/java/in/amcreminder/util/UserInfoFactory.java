package in.amcreminder.util;

import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.model.entity.User;

public class UserInfoFactory {

    public static UserInfo create(User user) {
        if (user == null) {
            return new UserInfo("system", "system", "System");
        }
        String fullName = user.getFullName();
        return new UserInfo(user.get_id(), user.getEmail(), fullName != null ? fullName : user.getEmail());
    }
}
