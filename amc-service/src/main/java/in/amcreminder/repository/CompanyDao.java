package in.amcreminder.repository;

import in.amcreminder.lib.mongo.repository.MongoAbstractDao;
import in.amcreminder.model.entity.Company;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CompanyDao extends MongoAbstractDao<Company> {

    public CompanyDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<Company> getEntityClass() {
        return Company.class;
    }

    public Company findByEmail(String email) {
        return findOne(Criteria.where("email").is(email));
    }

    public Company findByPhone(String phone) {
        return findOne(Criteria.where("phone").is(phone));
    }

    public boolean existsByEmail(String email) {
        return count(Criteria.where("email").is(email)) > 0;
    }

    public List<Company> searchCompanies(String searchTerm, int page, int size) {
        Query query = buildSearchQuery(searchTerm);
        query.with(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return find(query);
    }

    public long countSearchCompanies(String searchTerm) {
        Query query = buildSearchQuery(searchTerm);
        return count(query);
    }

    private Query buildSearchQuery(String searchTerm) {
        if (StringUtils.isBlank(searchTerm)) {
            return new Query();
        }
        String escaped = StringUtils.replace(searchTerm.trim(), "\\", "\\\\");
        Criteria searchCriteria = new Criteria().orOperator(
                Criteria.where("businessName").regex(escaped, "i"),
                Criteria.where("email").regex(escaped, "i"),
                Criteria.where("phone").regex(escaped, "i"),
                Criteria.where("ownerName").regex(escaped, "i"),
                Criteria.where("city").regex(escaped, "i")
        );
        return new Query(searchCriteria);
    }
}
