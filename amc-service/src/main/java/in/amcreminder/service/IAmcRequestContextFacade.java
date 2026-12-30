package in.amcreminder.service;

import in.amcreminder.model.entity.Company;
import in.amcreminder.model.entity.User;

public interface IAmcRequestContextFacade {
    User getUser();

    Company getCompany();

    String getCompanyId();
}
