package in.amcreminder.repository;

import in.amcreminder.lib.mongo.repository.MongoAbstractDao;
import in.amcreminder.model.entity.SubscriptionPlanDefinition;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SubscriptionPlanDao extends MongoAbstractDao<SubscriptionPlanDefinition> {

    public SubscriptionPlanDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<SubscriptionPlanDefinition> getEntityClass() {
        return SubscriptionPlanDefinition.class;
    }

    public SubscriptionPlanDefinition findByCode(String code) {
        return findOne(Criteria.where("code").is(code));
    }

    public List<SubscriptionPlanDefinition> findAllActive() {
        return find(Criteria.where("active").is(true));
    }
}
