package backend.academy.linktracker.bot.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties("app.kafka.consumer")
public class KafkaConsumerProperties {

    private String topic = "link-updates";
    private int maxRetries = 3;
    private long retryBackoffMs = 1000L;
}
