package in.amcreminder.repository;

import in.amcreminder.lib.mongo.repository.CompanyBasedMongoAbstractDao;

import in.amcreminder.enums.ReminderJobStatus;
import in.amcreminder.model.entity.ReminderJob;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public class ReminderJobDao extends CompanyBasedMongoAbstractDao<ReminderJob> {

    public ReminderJobDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<ReminderJob> getEntityClass() {
        return ReminderJob.class;
    }

    public ReminderJob findExistingJob(String companyId, String amcContractId, int offsetDays) {
        Criteria criteria = Criteria.where("companyId").is(companyId)
                .and("amcContractId").is(amcContractId)
                .and("offsetDays").is(offsetDays);
        return findOne(criteria);
    }

    public List<ReminderJob> findDueJobs(Date now, int limit) {
        Criteria criteria = Criteria.where("status").is(ReminderJobStatus.PENDING)
                .and("scheduledAt").lte(now)
                .andOperator(
                        new Criteria().orOperator(
                                Criteria.where("lockedUntil").exists(false),
                                Criteria.where("lockedUntil").is(null),
                                Criteria.where("lockedUntil").lte(now)
                        )
                );
        Query query = new Query(criteria)
                .with(Sort.by(Sort.Direction.ASC, "scheduledAt"))
                .limit(limit);
        return find(query);
    }

    public ReminderJob claimJob(String jobId, Date now, Date lockUntil) {
        Criteria criteria = Criteria.where("_id").is(jobId)
                .and("status").is(ReminderJobStatus.PENDING)
                .and("scheduledAt").lte(now)
                .andOperator(
                        new Criteria().orOperator(
                                Criteria.where("lockedUntil").exists(false),
                                Criteria.where("lockedUntil").is(null),
                                Criteria.where("lockedUntil").lte(now)
                        )
                );

        Update update = new Update()
                .set("status", ReminderJobStatus.PROCESSING)
                .set("lockedUntil", lockUntil)
                .set("updatedAt", now);

        FindAndModifyOptions options = FindAndModifyOptions.options().returnNew(true);
        return findAndModify(criteria, update, options, ReminderJob.class);
    }

    public long recoverAbandonedJobs(Date now) {
        Criteria criteria = Criteria.where("status").is(ReminderJobStatus.PROCESSING)
                .and("lockedUntil").lte(now);

        Update update = new Update()
                .set("status", ReminderJobStatus.PENDING)
                .set("lockedUntil", null)
                .set("lastError", "Recovered from abandoned PROCESSING lock at " + now)
                .set("updatedAt", now);

        return getMongoTemplate().updateMulti(new Query(criteria), update, ReminderJob.class).getModifiedCount();
    }

    public void cancelPendingJobsForContract(String amcContractId, String companyId) {
        Criteria criteria = Criteria.where("amcContractId").is(amcContractId)
                .and("companyId").is(companyId)
                .and("status").is(ReminderJobStatus.PENDING);

        Update update = new Update()
                .set("status", ReminderJobStatus.CANCELLED)
                .set("updatedAt", new Date());

        getMongoTemplate().updateMulti(new Query(criteria), update, ReminderJob.class);
    }

    public List<ReminderJob> findByAmcContractId(String amcContractId, String companyId) {
        return find(Criteria.where("amcContractId").is(amcContractId).and("companyId").is(companyId));
    }

    public List<ReminderJob> searchJobs(String companyId, ReminderJobStatus status, int page, int size) {
        Criteria criteria = Criteria.where("companyId").is(companyId);
        if (status != null) {
            criteria = criteria.and("status").is(status);
        }
        Query query = new Query(criteria).with(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "scheduledAt")));
        return find(query);
    }

    public long countSearchJobs(String companyId, ReminderJobStatus status) {
        Criteria criteria = Criteria.where("companyId").is(companyId);
        if (status != null) {
            criteria = criteria.and("status").is(status);
        }
        return count(criteria);
    }
}
