package in.amcreminder.lib.mongo.model;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Data
@ConfigurationProperties(prefix = "mongodb")
public class MultiMongoProperties {

    private int minConnectionsPerHost = 2;
    private int maxConnectionsPerHost = 100;
    private int threadsAllowedToBlockForConnectionMultiplier = 5;
    private int maxWaitTimeMS = 120000;
    private int connectTimeout = 20000;
    private int serverSelectionTimeoutMs = 30000;
    private int socketTimeout = 60000;
    private int maxIdleTimeMs = 60000;
    private String readPreference;
    private String replicaSet;
    private boolean enabled = true;
    private MongoDataSource source;

    public String getConnectionSettings() {
        StringBuilder builder = new StringBuilder();
        if (getConnectTimeout() > 0)
            builder.append("&connectTimeoutMS=").append(getConnectTimeout());
        if (getSocketTimeout() > 0)
            builder.append("&socketTimeoutMS=").append(getSocketTimeout());
        if (getMinConnectionsPerHost() > 0)
            builder.append("&minPoolSize=").append(getMinConnectionsPerHost());
        if (getMaxConnectionsPerHost() > 0)
            builder.append("&maxPoolSize=").append(getMaxConnectionsPerHost());
        if (getServerSelectionTimeoutMs() > 0)
            builder.append("&serverselectiontimeoutms=").append(getServerSelectionTimeoutMs());
        if (getThreadsAllowedToBlockForConnectionMultiplier() > 0)
            builder.append("&waitqueuemultiple=").append(getThreadsAllowedToBlockForConnectionMultiplier());
        if (getMaxWaitTimeMS() > 0)
            builder.append("&waitqueuetimeoutms=").append(getMaxWaitTimeMS());
        if (getReadPreference() != null)
            builder.append("&readpreference=").append(getReadPreference());
        if (getReplicaSet() != null)
            builder.append("&replicaSet=").append(getReplicaSet());
        return builder.toString();
    }

    @Data
    public static class MongoDataSource {
        private String uri;
        private String nodes;
        private String username;
        private String password;
        private String database = "amc_reminder";
        private String authSource = "admin";
        private Boolean primary;

        public String getConnectionUri() {
            if (StringUtils.hasText(uri)) {
                return uri;
            }
            StringBuilder builder = new StringBuilder("mongodb://");
            if (StringUtils.hasText(username) && StringUtils.hasText(password)) {
                builder.append(username);
                builder.append(":");
                builder.append(URLEncoder.encode(password, StandardCharsets.UTF_8));
                builder.append("@");
            }
            builder.append(StringUtils.hasText(nodes) ? nodes : "localhost:27017");
            builder.append("/");
            builder.append(database);
            builder.append("?");
            if (authSource != null) {
                builder.append("authSource=").append(authSource);
            }
            return builder.toString();
        }
    }
}
