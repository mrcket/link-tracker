package backend.academy.linktracker.bot.kafka;

import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.bot.TestcontainersConfiguration;
import backend.academy.linktracker.common.dto.LinkUpdate;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutionException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest(properties = {"spring.kafka.listener.auto-startup=true"})
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@EnableWireMock
class LinkUpdateConsumerIntegrationTest {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry;

    @MockitoBean
    private TelegramBot telegramBot;

    @Value("${app.kafka.consumer.topic:link-updates}")
    private String topic;

    @Test
    void consume_validUpdate_sendsTelegramMessages() throws ExecutionException, InterruptedException {
        LinkUpdate update = new LinkUpdate(1L, "https://github.com/user/repo", "New issue", List.of(111L, 222L));

        kafkaTemplate.send(topic, "1", update).get();

        await().atMost(Duration.ofSeconds(15))
                .untilAsserted(() -> verify(telegramBot, atLeastOnce()).execute(any(SendMessage.class)));
    }

    @Test
    void consume_emptyChatIds_doesNotSendMessages() throws ExecutionException, InterruptedException {
        LinkUpdate update = new LinkUpdate(2L, "https://github.com/user/repo2", "msg", List.of());

        kafkaTemplate.send(topic, "2", update).get();

        Thread.sleep(3000);
        verify(telegramBot, never()).execute(any(SendMessage.class));
    }
}
