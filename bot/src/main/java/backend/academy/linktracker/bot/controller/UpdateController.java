package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.common.dto.LinkUpdate;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
public class UpdateController {

    private final TelegramBot telegramBot;

    @PostMapping("/updates")
    public ResponseEntity<Void> receiveUpdate(@RequestBody @Valid LinkUpdate update) {
        if (update.getTgChatIds() == null || update.getTgChatIds().isEmpty()) {
            return ResponseEntity.ok().build();
        }

        String text = formatUpdate(update);
        for (Long chatId : update.getTgChatIds()) {
            try {
                telegramBot.execute(new SendMessage(chatId.longValue(), text));
                log.atDebug()
                    .addKeyValue("chatId", chatId)
                    .addKeyValue("url", update.getUrl())
                    .log("Update notification sent");
            } catch (Exception e) {
                log.atError()
                    .addKeyValue("chatId", chatId)
                    .setCause(e)
                    .log("Failed to send update notification");
            }
        }
        return ResponseEntity.ok().build();
    }

    private String formatUpdate(LinkUpdate update) {
        return "🔔 Обновление по ссылке:\n🔗 " + update.getUrl()
            + "\n" + update.getDescription();
    }
}
