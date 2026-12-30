package in.amcreminder.repository;

import in.amcreminder.lib.mongo.repository.CompanyBasedMongoAbstractDao;
import in.amcreminder.model.entity.OrderSubscription;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderSubscriptionDao extends CompanyBasedMongoAbstractDao<OrderSubscription> {

    public OrderSubscriptionDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<OrderSubscription> getEntityClass() {
        return OrderSubscription.class;
    }

    public List<OrderSubscription> findActiveSubscriptions(String companyId) {
        Query query = new Query(Criteria.where("companyId").is(companyId).and("status").is("ACTIVE"));
        return find(query);
    }

    public List<OrderSubscription> findByCompanyAndBusinessType(String companyId, String businessTypeCode, int page, int size) {
        Criteria criteria = Criteria.where("companyId").is(companyId);
        if (businessTypeCode != null) {
            criteria = criteria.and("businessTypeCode").is(businessTypeCode);
        }
        Query query = new Query(criteria).with(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return find(query);
    }

    public long countByCompanyAndBusinessType(String companyId, String businessTypeCode) {
        Criteria criteria = Criteria.where("companyId").is(companyId);
        if (businessTypeCode != null) {
            criteria = criteria.and("businessTypeCode").is(businessTypeCode);
        }
        return count(new Query(criteria));
    }
}
