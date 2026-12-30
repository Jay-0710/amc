package in.amcreminder.lib.mongo.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import in.amcreminder.lib.mongo.model.MultiMongoProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration
@EnableConfigurationProperties(MultiMongoProperties.class)
public class MongoConfig {

    private final MultiMongoProperties properties;

    @Autowired
    public MongoConfig(MultiMongoProperties properties) {
        this.properties = properties;
    }

    @Bean
    @Primary
    public MongoClient mongoClient() {
        String connectionString = properties.getSource() != null
                ? properties.getSource().getConnectionUri() + properties.getConnectionSettings()
                : "mongodb://localhost:27017/amc_reminder";
        return MongoClients.create(connectionString);
    }

    @Bean
    @Primary
    public MongoTemplate mongoTemplate() {
        String dbName = properties.getSource() != null && properties.getSource().getDatabase() != null
                ? properties.getSource().getDatabase()
                : "amc_reminder";
        return new MongoTemplate(mongoClient(), dbName);
    }
}
