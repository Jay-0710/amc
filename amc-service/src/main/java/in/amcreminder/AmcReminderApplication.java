package in.amcreminder;

import in.amcreminder.lib.mongo.model.MultiMongoProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ComponentScan(basePackages = "in.amcreminder")
@EnableScheduling
@EnableConfigurationProperties(MultiMongoProperties.class)
public class AmcReminderApplication {

    public static void main(String[] args) {
        SpringApplication.run(AmcReminderApplication.class, args);
    }
}
