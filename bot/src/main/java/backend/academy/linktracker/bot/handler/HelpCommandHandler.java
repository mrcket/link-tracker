package backend.academy.linktracker.bot.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class HelpCommandHandler implements CommandHandler {

    private static final String COMMAND = "/help";

    @Override
    public boolean supports(String command) {
        return COMMAND.equalsIgnoreCase(command);
    }

    @Override
    public String handle(Long chatId, String args) {
        log.atInfo()
            .setMessage("Handling /help command")
            .addKeyValue("chatId", chatId)
            .log();
        return """
                Доступные команды:
                /start - приветствие
                /help  - список команд
                """;
    }
}
