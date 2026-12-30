package in.amcreminder.repository;

import in.amcreminder.lib.mongo.repository.CompanyBasedMongoAbstractDao;
import in.amcreminder.model.entity.Product;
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
public class ProductDao extends CompanyBasedMongoAbstractDao<Product> {

    public ProductDao(MongoTemplate mongoTemplate) {
        super(mongoTemplate);
    }

    @Override
    protected Class<Product> getEntityClass() {
        return Product.class;
    }

    public List<Product> findByCategory(String category, String companyId) {
        return find(Criteria.where("companyId").is(companyId).and("productCategory").is(category).and("active").is(true));
    }

    public List<Product> searchProducts(String companyId, String category, String searchTerm, int page, int size) {
        Query query = buildSearchQuery(companyId, category, searchTerm);
        query.with(PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "productName")));
        return find(query);
    }

    public long countSearchProducts(String companyId, String category, String searchTerm) {
        Query query = buildSearchQuery(companyId, category, searchTerm);
        return count(query);
    }

    private Query buildSearchQuery(String companyId, String category, String searchTerm) {
        List<Criteria> criteriaList = new ArrayList<>();
        criteriaList.add(Criteria.where("companyId").is(companyId));
        criteriaList.add(Criteria.where("active").is(true));

        if (StringUtils.isNotBlank(category)) {
            criteriaList.add(Criteria.where("productCategory").is(category));
        }

        if (StringUtils.isNotBlank(searchTerm)) {
            String escaped = StringUtils.replace(searchTerm.trim(), "\\", "\\\\");
            criteriaList.add(Criteria.where("productName").regex(escaped, "i"));
        }

        return new Query(new Criteria().andOperator(criteriaList.toArray(new Criteria[0])));
    }
}
