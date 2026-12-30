package in.amcreminder.repository;

import in.amcreminder.lib.mongo.repository.CompanyBasedMongoAbstractDao;
import in.amcreminder.model.entity.ServiceVisit;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ServiceVisitDao extends CompanyBasedMongoAbstractDao<ServiceVisit> {

    public ServiceVisitDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<ServiceVisit> getEntityClass() {
        return ServiceVisit.class;
    }

    public List<ServiceVisit> findByServiceRequestId(String serviceRequestId, String companyId) {
        Query query = new Query(Criteria.where("serviceRequestId").is(serviceRequestId).and("companyId").is(companyId));
        query.with(Sort.by(Sort.Direction.ASC, "visitNumber"));
        return find(query);
    }

    public List<ServiceVisit> findByEmployee(String employeeUserId, String companyId) {
        Query query = new Query(Criteria.where("employeeUserId").is(employeeUserId).and("companyId").is(companyId));
        query.with(Sort.by(Sort.Direction.DESC, "visitDate"));
        return find(query);
    }

    public long countVisitsForRequest(String serviceRequestId, String companyId) {
        return count(Criteria.where("serviceRequestId").is(serviceRequestId).and("companyId").is(companyId));
    }
}
