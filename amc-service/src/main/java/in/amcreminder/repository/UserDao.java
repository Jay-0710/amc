package in.amcreminder.repository;

import in.amcreminder.enums.UserRole;
import in.amcreminder.lib.mongo.repository.CompanyBasedMongoAbstractDao;
import in.amcreminder.model.entity.User;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserDao extends CompanyBasedMongoAbstractDao<User> {

    public UserDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<User> getEntityClass() {
        return User.class;
    }

    public User findByEmail(String email) {
        return findOne(Criteria.where("email").is(email));
    }

    public boolean existsByEmail(String email) {
        return count(Criteria.where("email").is(email)) > 0;
    }

    public List<User> findAllByCompanyId(String companyId) {
        return findAllForCompany(companyId);
    }

    public List<User> findEmployeesByCompanyId(String companyId) {
        return find(Criteria.where("companyId").is(companyId).and("role").is(UserRole.EMPLOYEE));
    }

    public User findEmployeeByIdForCompany(String id, String companyId) {
        return findOne(Criteria.where("_id").is(id).and("companyId").is(companyId));
    }
}
