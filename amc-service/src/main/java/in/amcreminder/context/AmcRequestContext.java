package in.amcreminder.context;

import in.amcreminder.model.entity.Company;
import in.amcreminder.model.entity.User;

public class AmcRequestContext {
    private static final ThreadLocal<User> thLocalUser = new ThreadLocal<>();
    private static final ThreadLocal<Company> thLocalCompany = new ThreadLocal<>();

    public static void init(User user, Company company) {
        thLocalUser.set(user);
        thLocalCompany.set(company);
    }

    public static User getUser() {
        return thLocalUser.get();
    }

    public static Company getCompany() {
        return thLocalCompany.get();
    }

    public static String getCompanyId() {
        Company company = thLocalCompany.get();
        return company != null ? company.get_id() : null;
    }

    public static void destroy() {
        thLocalUser.remove();
        thLocalCompany.remove();
    }
}
