package in.amcreminder.service;

import in.amcreminder.context.AmcRequestContext;
import in.amcreminder.model.entity.Company;
import in.amcreminder.model.entity.User;
import org.springframework.stereotype.Component;

@Component
public class AmcRequestContextFacade implements IAmcRequestContextFacade {

    @Override
    public User getUser() {
        return AmcRequestContext.getUser();
    }

    @Override
    public Company getCompany() {
        return AmcRequestContext.getCompany();
    }

    @Override
    public String getCompanyId() {
        return AmcRequestContext.getCompanyId();
    }
}
