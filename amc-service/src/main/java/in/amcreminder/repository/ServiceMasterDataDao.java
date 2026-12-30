package in.amcreminder.repository;

import in.amcreminder.enums.MasterDataType;
import in.amcreminder.lib.mongo.repository.CompanyBasedMongoAbstractDao;
import in.amcreminder.model.entity.ServiceMasterData;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ServiceMasterDataDao extends CompanyBasedMongoAbstractDao<ServiceMasterData> {

    public ServiceMasterDataDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<ServiceMasterData> getEntityClass() {
        return ServiceMasterData.class;
    }

    public List<ServiceMasterData> findByType(MasterDataType type, String companyId) {
        return find(Criteria.where("companyId").is(companyId).and("type").is(type).and("active").is(true));
    }

    public ServiceMasterData findByNameAndType(String name, MasterDataType type, String companyId) {
        return findOne(Criteria.where("companyId").is(companyId).and("type").is(type).and("name").regex("^" + name + "$", "i"));
    }
}
