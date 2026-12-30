package in.amcreminder.repository;

import in.amcreminder.lib.mongo.repository.CompanyBasedMongoAbstractDao;

import in.amcreminder.enums.NotificationStatus;
import in.amcreminder.model.entity.NotificationLog;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class NotificationLogDao extends CompanyBasedMongoAbstractDao<NotificationLog> {

    public NotificationLogDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<NotificationLog> getEntityClass() {
        return NotificationLog.class;
    }

    public List<NotificationLog> findByReminderJobId(String reminderJobId, String companyId) {
        return find(Criteria.where("reminderJobId").is(reminderJobId).and("companyId").is(companyId));
    }

    public NotificationLog findByProviderMessageId(String providerMessageId) {
        return findOne(Criteria.where("providerMessageId").is(providerMessageId));
    }

    public List<NotificationLog> findLogsForCompany(String companyId, int page, int size) {
        Query query = new Query(Criteria.where("companyId").is(companyId))
                .with(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "sentAt")));
        return find(query);
    }

    public long countLogsForCompany(String companyId) {
        return count(Criteria.where("companyId").is(companyId));
    }

    public long countByStatus(String companyId, NotificationStatus status) {
        return count(Criteria.where("companyId").is(companyId).and("status").is(status));
    }
}
