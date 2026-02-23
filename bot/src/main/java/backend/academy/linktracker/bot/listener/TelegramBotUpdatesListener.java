package backend.academy.linktracker.bot.listener;

import backend.academy.linktracker.bot.service.MessageHandlerService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramBotUpdatesListener implements UpdatesListener {

    private final TelegramBot telegramBot;
    private final MessageHandlerService messageHandlerService;

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
        log.atInfo()
            .setMessage("Telegram bot updates listener started")
            .log();
    }

    @PreDestroy
    public void destroy() {
        telegramBot.removeGetUpdatesListener();
        log.atInfo()
            .setMessage("Telegram bot updates listener stopped")
            .log();
    }

    @Override
    public int process(List<Update> updates) {
        for (Update update : updates) {
            log.atDebug()
                .setMessage("Processing update")
                .addKeyValue("updateId", update.updateId())
                .log();

            try {
                if (update.message() != null) {
                    messageHandlerService.handleMessage(update.message());
                }
            } catch (Exception e) {
                log.atError()
                    .setMessage("Error while processing update")
                    .addKeyValue("updateId", update.updateId())
                    .setCause(e)
                    .log();
            }
        }
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }
}
