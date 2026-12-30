package in.amcreminder.repository;

import in.amcreminder.lib.mongo.repository.CompanyBasedMongoAbstractDao;
import in.amcreminder.model.entity.ReturnableItemLedger;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ReturnableItemLedgerDao extends CompanyBasedMongoAbstractDao<ReturnableItemLedger> {

    public ReturnableItemLedgerDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<ReturnableItemLedger> getEntityClass() {
        return ReturnableItemLedger.class;
    }

    public ReturnableItemLedger findLatestCustomerEntry(String companyId, String customerId, String assetType) {
        Criteria criteria = Criteria.where("companyId").is(companyId).and("customerId").is(customerId);
        if (assetType != null) {
            criteria = criteria.and("assetType").is(assetType);
        }
        Query query = new Query(criteria).with(Sort.by(Sort.Direction.DESC, "transactionDate", "createdAt")).limit(1);
        return findOne(query);
    }

    public List<ReturnableItemLedger> findCustomerTransactions(String companyId, String customerId, String assetType, int page, int size) {
        Criteria criteria = Criteria.where("companyId").is(companyId).and("customerId").is(customerId);
        if (assetType != null) {
            criteria = criteria.and("assetType").is(assetType);
        }
        Query query = new Query(criteria)
                .with(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "transactionDate", "createdAt")));
        return find(query);
    }

    public long countCustomerTransactions(String companyId, String customerId, String assetType) {
        Criteria criteria = Criteria.where("companyId").is(companyId).and("customerId").is(customerId);
        if (assetType != null) {
            criteria = criteria.and("assetType").is(assetType);
        }
        return count(new Query(criteria));
    }
}
