package backend.academy.linktracker.scrapper.config;

import backend.academy.linktracker.scrapper.properties.KafkaTopicProperties;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin.NewTopics;

@Configuration
@ConditionalOnProperty(name = "app.notification.transport", havingValue = "kafka", matchIfMissing = true)
public class KafkaProducerConfig {

    @Bean
    public NewTopics linkUpdatesTopics(KafkaTopicProperties props) {
        return new NewTopics(TopicBuilder.name(props.getName())
                .partitions(props.getPartitions())
                .replicas(props.getReplicationFactor())
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, String.valueOf(props.getMinInSyncReplicas()))
                .config(TopicConfig.RETENTION_MS_CONFIG, String.valueOf(props.getRetentionMs()))
                .build());
    }
}
