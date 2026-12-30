package in.amcreminder.repository;

import in.amcreminder.lib.mongo.repository.CompanyBasedMongoAbstractDao;
import in.amcreminder.model.entity.CanInventoryLedger;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CanInventoryLedgerDao extends CompanyBasedMongoAbstractDao<CanInventoryLedger> {

    public CanInventoryLedgerDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<CanInventoryLedger> getEntityClass() {
        return CanInventoryLedger.class;
    }

    public CanInventoryLedger findLatestByCustomer(String customerId, String companyId) {
        Query query = new Query(Criteria.where("customerId").is(customerId).and("companyId").is(companyId));
        query.with(Sort.by(Sort.Direction.DESC, "transactionDate"));
        query.limit(1);
        return findOne(query);
    }

    public List<CanInventoryLedger> findHistoryByCustomer(String customerId, String companyId) {
        Query query = new Query(Criteria.where("customerId").is(customerId).and("companyId").is(companyId));
        query.with(Sort.by(Sort.Direction.DESC, "transactionDate"));
        return find(query);
    }
}
