package in.amcreminder.repository;

import in.amcreminder.lib.mongo.repository.MongoAbstractDao;
import in.amcreminder.model.entity.OrderDeliveryBusinessType;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderDeliveryBusinessTypeDao extends MongoAbstractDao<OrderDeliveryBusinessType> {

    public OrderDeliveryBusinessTypeDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<OrderDeliveryBusinessType> getEntityClass() {
        return OrderDeliveryBusinessType.class;
    }

    public OrderDeliveryBusinessType findByCode(String code) {
        return findOne(Criteria.where("code").is(code));
    }

    public List<OrderDeliveryBusinessType> findAllActive() {
        Query query = new Query(Criteria.where("active").is(true))
                .with(Sort.by(Sort.Direction.ASC, "displayName"));
        return find(query);
    }
}
