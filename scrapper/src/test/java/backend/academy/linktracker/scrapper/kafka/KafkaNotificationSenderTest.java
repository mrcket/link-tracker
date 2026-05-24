package backend.academy.linktracker.scrapper.kafka;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.common.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import backend.academy.linktracker.scrapper.service.KafkaNotificationSender;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.List;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.kafka.autoconfigure.KafkaConnectionDetails;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {"app.notification.transport=kafka"})
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class KafkaNotificationSenderTest {

    @Autowired
    private KafkaNotificationSender kafkaNotificationSender;

    @Autowired
    private KafkaConnectionDetails kafkaConnectionDetails;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.kafka.topic.name:link-updates}")
    private String topic;

    @Test
    void sendUpdate_publishesMessageToKafkaTopic() throws Exception {
        LinkUpdate update = new LinkUpdate(42L, "https://github.com/user/repo", "New issue", List.of(100L, 200L));

        kafkaNotificationSender.sendUpdate(update);

        var bootstrapServers = String.join(",", kafkaConnectionDetails.getBootstrapServers());
        var consumerProps = new java.util.HashMap<String, Object>();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "test-group-sender");
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        try (var consumer = new KafkaConsumer<String, String>(consumerProps)) {
            consumer.subscribe(List.of(topic));
            var records = consumer.poll(Duration.ofSeconds(10));

            assertThat(records.count()).isGreaterThanOrEqualTo(1);
            var record = records.iterator().next();
            assertThat(record.key()).isEqualTo("42");

            var parsed = objectMapper.readValue(record.value(), LinkUpdate.class);
            assertThat(parsed.getUrl()).isEqualTo("https://github.com/user/repo");
            assertThat(parsed.getDescription()).isEqualTo("New issue");
            assertThat(parsed.getTgChatIds()).containsExactly(100L, 200L);
        }
    }

    @Test
    void sendUpdate_transportIsKafka_kafkaSenderBeanExists() {
        assertThat(kafkaNotificationSender).isNotNull();
    }
}
