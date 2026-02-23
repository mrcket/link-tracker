package backend.academy.linktracker.bot.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StartCommandHandler implements CommandHandler {

    private static final String COMMAND = "/start";

    @Override
    public boolean supports(String command) {
        return COMMAND.equalsIgnoreCase(command);
    }

    @Override
    public String handle(Long chatId, String args) {
        log.atInfo()
            .setMessage("Handling /start command")
            .addKeyValue("chatId", chatId)
            .log();
        return "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.";
    }
}
