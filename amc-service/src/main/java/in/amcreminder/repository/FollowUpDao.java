package in.amcreminder.repository;

import in.amcreminder.lib.mongo.repository.CompanyBasedMongoAbstractDao;

import in.amcreminder.enums.FollowUpStatus;
import in.amcreminder.model.entity.FollowUp;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public class FollowUpDao extends CompanyBasedMongoAbstractDao<FollowUp> {

    public FollowUpDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<FollowUp> getEntityClass() {
        return FollowUp.class;
    }

    public List<FollowUp> findByCustomerId(String customerId, String companyId) {
        return find(Criteria.where("customerId").is(customerId).and("companyId").is(companyId));
    }

    public List<FollowUp> findByAmcContractId(String amcContractId, String companyId) {
        return find(Criteria.where("amcContractId").is(amcContractId).and("companyId").is(companyId));
    }

    public List<FollowUp> findPendingFollowUps(String companyId, Date asOfDate, int page, int size) {
        Criteria criteria = Criteria.where("companyId").is(companyId)
                .and("status").is(FollowUpStatus.OPEN);
        if (asOfDate != null) {
            criteria = criteria.and("nextFollowUpAt").lte(asOfDate);
        }
        Query query = new Query(criteria).with(PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "nextFollowUpAt")));
        return find(query);
    }

    public long countPendingFollowUps(String companyId) {
        return count(Criteria.where("companyId").is(companyId).and("status").is(FollowUpStatus.OPEN));
    }

    public List<FollowUp> searchFollowUps(String companyId, FollowUpStatus status, int page, int size) {
        Criteria criteria = Criteria.where("companyId").is(companyId);
        if (status != null) {
            criteria = criteria.and("status").is(status);
        }
        Query query = new Query(criteria).with(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return find(query);
    }

    public long countSearchFollowUps(String companyId, FollowUpStatus status) {
        Criteria criteria = Criteria.where("companyId").is(companyId);
        if (status != null) {
            criteria = criteria.and("status").is(status);
        }
        return count(criteria);
    }
}
