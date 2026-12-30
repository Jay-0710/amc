package in.amcreminder.repository;

import in.amcreminder.lib.mongo.repository.CompanyBasedMongoAbstractDao;

import in.amcreminder.enums.EquipmentCategory;
import in.amcreminder.enums.EquipmentStatus;
import in.amcreminder.model.entity.Equipment;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class EquipmentDao extends CompanyBasedMongoAbstractDao<Equipment> {

    public EquipmentDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<Equipment> getEntityClass() {
        return Equipment.class;
    }

    public List<Equipment> findByCustomerId(String customerId, String companyId) {
        return find(Criteria.where("customerId").is(customerId).and("companyId").is(companyId));
    }

    public Equipment findBySerialNumber(String serialNumber, String companyId) {
        return findOne(Criteria.where("serialNumber").is(serialNumber).and("companyId").is(companyId));
    }

    public List<Equipment> searchEquipment(String companyId, String customerId, EquipmentCategory category, EquipmentStatus status, int page, int size) {
        Query query = buildQuery(companyId, customerId, category, status);
        query.with(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return find(query);
    }

    public long countEquipment(String companyId, String customerId, EquipmentCategory category, EquipmentStatus status) {
        Query query = buildQuery(companyId, customerId, category, status);
        return count(query);
    }

    private Query buildQuery(String companyId, String customerId, EquipmentCategory category, EquipmentStatus status) {
        List<Criteria> criteriaList = new ArrayList<>();
        criteriaList.add(Criteria.where("companyId").is(companyId));

        if (StringUtils.isNotBlank(customerId)) {
            criteriaList.add(Criteria.where("customerId").is(customerId));
        }
        if (category != null) {
            criteriaList.add(Criteria.where("category").is(category));
        }
        if (status != null) {
            criteriaList.add(Criteria.where("status").is(status));
        }

        return new Query(new Criteria().andOperator(criteriaList.toArray(new Criteria[0])));
    }
}
