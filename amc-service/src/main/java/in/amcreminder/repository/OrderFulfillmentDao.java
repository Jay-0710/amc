package in.amcreminder.repository;

import in.amcreminder.enums.FulfillmentStatus;
import in.amcreminder.lib.mongo.repository.CompanyBasedMongoAbstractDao;
import in.amcreminder.model.entity.OrderFulfillment;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Repository
public class OrderFulfillmentDao extends CompanyBasedMongoAbstractDao<OrderFulfillment> {

    public OrderFulfillmentDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<OrderFulfillment> getEntityClass() {
        return OrderFulfillment.class;
    }

    public List<OrderFulfillment> findByDate(String companyId, Date start, Date end) {
        Query query = new Query(Criteria.where("companyId").is(companyId)
                .and("scheduledDate").gte(start).lte(end))
                .with(Sort.by(Sort.Direction.ASC, "scheduledDate"));
        return find(query);
    }

    public List<OrderFulfillment> findFulfillments(String companyId, String businessTypeCode,
                                                   FulfillmentStatus status, String assignedUserId,
                                                   Date start, Date end, int page, int size) {
        Query query = buildFilterQuery(companyId, businessTypeCode, status, assignedUserId, start, end);
        query.with(PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "scheduledDate")));
        return find(query);
    }

    public long countFulfillments(String companyId, String businessTypeCode,
                                  FulfillmentStatus status, String assignedUserId,
                                  Date start, Date end) {
        return count(buildFilterQuery(companyId, businessTypeCode, status, assignedUserId, start, end));
    }

    private Query buildFilterQuery(String companyId, String businessTypeCode,
                                   FulfillmentStatus status, String assignedUserId,
                                   Date start, Date end) {
        List<Criteria> criteria = new ArrayList<>();
        criteria.add(Criteria.where("companyId").is(companyId));

        if (businessTypeCode != null) {
            criteria.add(Criteria.where("businessTypeCode").is(businessTypeCode));
        }
        if (status != null) {
            criteria.add(Criteria.where("status").is(status));
        }
        if (assignedUserId != null) {
            criteria.add(Criteria.where("assignedUserId").is(assignedUserId));
        }
        if (start != null && end != null) {
            criteria.add(Criteria.where("scheduledDate").gte(start).lte(end));
        }

        return new Query(new Criteria().andOperator(criteria.toArray(new Criteria[0])));
    }
}
