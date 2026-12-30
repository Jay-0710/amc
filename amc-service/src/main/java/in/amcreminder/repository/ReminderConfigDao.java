package in.amcreminder.repository;

import in.amcreminder.lib.mongo.repository.CompanyBasedMongoAbstractDao;

import in.amcreminder.model.entity.ReminderConfig;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

@Repository
public class ReminderConfigDao extends CompanyBasedMongoAbstractDao<ReminderConfig> {

    public ReminderConfigDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<ReminderConfig> getEntityClass() {
        return ReminderConfig.class;
    }

    public ReminderConfig findByCompanyId(String companyId) {
        return findOne(Criteria.where("companyId").is(companyId));
    }
}
