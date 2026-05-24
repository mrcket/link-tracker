package backend.academy.linktracker.bot.configuration;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.botcommandscope.BotCommandScopeDefault;
import com.pengrad.telegrambot.request.SetMyCommands;
import com.pengrad.telegrambot.response.BaseResponse;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramBotMenuConfigurer {

    private final TelegramBot telegramBot;

    @PostConstruct
    public void configureCommands() {
        SetMyCommands setMyCommands = new SetMyCommands(
                        new BotCommand("/start", "Начать работу с ботом"),
                        new BotCommand("/help", "Показать список команд"),
                        new BotCommand("/track", "Начать отслеживание новой ссылки"),
                        new BotCommand("/untrack", "Остановить отслеживание ссылки"),
                        new BotCommand("/list", "Показать список отслеживаемых ссылок"),
                        new BotCommand("/cancel", "Прервать текущий диалог"))
                .scope(new BotCommandScopeDefault());

        try {
            BaseResponse response = telegramBot.execute(setMyCommands);
            if (response.isOk()) {
                log.atInfo()
                        .setMessage("Telegram bot menu commands configured successfully")
                        .log();
            } else {
                log.atError()
                        .setMessage("Failed to configure Telegram bot menu commands")
                        .addKeyValue("errorCode", response.errorCode())
                        .addKeyValue("description", response.description())
                        .log();
            }
        } catch (Exception e) {
            log.atError()
                    .setMessage("Exception while configuring Telegram bot menu commands")
                    .setCause(e)
                    .log();
        }
    }
}
