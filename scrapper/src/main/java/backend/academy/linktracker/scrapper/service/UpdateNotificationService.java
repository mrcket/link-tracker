package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.common.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.properties.ScrapperProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.notification.transport", havingValue = "http")
public class UpdateNotificationService implements NotificationSender {
    private final RestTemplate restTemplate;
    private final ScrapperProperties scrapperProperties;

    public void sendUpdate(LinkUpdate update) {
        String botUrl = scrapperProperties.getBotBaseUrl() + "/updates";
        try {
            restTemplate.postForEntity(botUrl, update, Void.class);
            log.atInfo()
                    .addKeyValue("url", update.getUrl())
                    .addKeyValue("chats", update.getTgChatIds())
                    .log("Update sent to bot");
        } catch (Exception e) {
            log.atError().addKeyValue("url", update.getUrl()).setCause(e).log("Failed to send update to bot");
        }
    }
}
