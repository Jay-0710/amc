package in.amcreminder.lib.mongo.repository;

import com.mongodb.client.result.DeleteResult;
import in.amcreminder.lib.mongo.common.UserInfo;
import in.amcreminder.lib.mongo.model.BaseMongoEntity;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.List;

public abstract class MongoAbstractDao<T extends BaseMongoEntity> {
    private final MongoTemplate mongoTemplate;

    public MongoAbstractDao(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    protected abstract Class<T> getEntityClass();

    public T findById(String id) {
        return mongoTemplate.findById(id, getEntityClass());
    }

    public List<T> findByIds(List<String> ids) {
        return mongoTemplate.find(new Query(Criteria.where("_id").in(ids)), getEntityClass());
    }

    public List<T> findAll() {
        return mongoTemplate.findAll(getEntityClass());
    }

    public T findOne(Criteria criteria) {
        return mongoTemplate.findOne(new Query(criteria), getEntityClass());
    }

    public T findOne(Query query) {
        return mongoTemplate.findOne(query, getEntityClass());
    }

    public List<T> find(Criteria criteria) {
        return mongoTemplate.find(new Query(criteria), getEntityClass());
    }

    public List<T> find(Query query) {
        return mongoTemplate.find(query, getEntityClass());
    }

    public long count(Criteria criteria) {
        return mongoTemplate.count(new Query(criteria), getEntityClass());
    }

    public long count(Query query) {
        return mongoTemplate.count(query, getEntityClass());
    }

    public T insert(T entity, UserInfo userInfo) {
        Date now = Date.from(Instant.now());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        entity.setCreatedByInfo(userInfo);
        entity.setUpdatedByInfo(userInfo);
        return mongoTemplate.insert(entity);
    }

    public Collection<T> insertAll(List<T> entities, UserInfo userInfo) {
        Date now = Date.from(Instant.now());
        for (T entity : entities) {
            entity.setCreatedAt(now);
            entity.setUpdatedAt(now);
            entity.setCreatedByInfo(userInfo);
            entity.setUpdatedByInfo(userInfo);
        }
        return mongoTemplate.insertAll(entities);
    }

    public T update(T entity, UserInfo userInfo) {
        Date now = Date.from(Instant.now());
        entity.setUpdatedAt(now);
        entity.setUpdatedByInfo(userInfo);
        return mongoTemplate.save(entity);
    }

    public DeleteResult remove(T entity) {
        return mongoTemplate.remove(entity);
    }

    public <S> S findAndModify(Criteria criteria, Update update, FindAndModifyOptions options, Class<S> entityClass) {
        Query query = new Query(criteria);
        return mongoTemplate.findAndModify(query, update, options, entityClass);
    }

    protected MongoTemplate getMongoTemplate() {
        return mongoTemplate;
    }
}
