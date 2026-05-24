package backend.academy.linktracker.bot.kafka;

import backend.academy.linktracker.common.dto.LinkUpdate;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkUpdateConsumer {

    private final TelegramBot telegramBot;

    @KafkaListener(topics = "${app.kafka.consumer.topic:link-updates}")
    public void consume(LinkUpdate update) {
        if (update.getTgChatIds() == null || update.getTgChatIds().isEmpty()) {
            return;
        }
        String text = formatUpdate(update);
        for (Long chatId : update.getTgChatIds()) {
            try {
                telegramBot.execute(new SendMessage(chatId, text));
                log.atDebug()
                        .addKeyValue("chatId", chatId)
                        .addKeyValue("url", update.getUrl())
                        .log("Kafka update notification sent");
            } catch (Exception e) {
                log.atError().addKeyValue("chatId", chatId).setCause(e).log("Failed to send Kafka update notification");
                throw e;
            }
        }
    }

    private static String formatUpdate(LinkUpdate update) {
        return "🔔 Обновление по ссылке:\n🔗 " + update.getUrl() + "\n" + update.getDescription();
    }
}
