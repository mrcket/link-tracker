package backend.academy.linktracker.scrapper.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties("app.kafka.topic")
public class KafkaTopicProperties {

    private String name = "link-updates";
    private int partitions = 3;
    private short replicationFactor = 3;
    private int minInSyncReplicas = 2;
    private long retentionMs = 604800000L;
}
