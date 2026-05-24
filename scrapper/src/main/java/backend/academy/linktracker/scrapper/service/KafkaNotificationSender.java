package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.common.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.properties.KafkaTopicProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.notification.transport", havingValue = "kafka", matchIfMissing = true)
public class KafkaNotificationSender implements NotificationSender {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaTopicProperties topicProperties;

    @Override
    public void sendUpdate(LinkUpdate update) {
        kafkaTemplate
                .send(topicProperties.getName(), String.valueOf(update.getId()), update)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.atError()
                                .addKeyValue("url", update.getUrl())
                                .setCause(ex)
                                .log("Failed to send update to Kafka");
                    } else {
                        log.atInfo()
                                .addKeyValue("url", update.getUrl())
                                .addKeyValue(
                                        "partition", result.getRecordMetadata().partition())
                                .log("Update sent to Kafka");
                    }
                });
    }
}
