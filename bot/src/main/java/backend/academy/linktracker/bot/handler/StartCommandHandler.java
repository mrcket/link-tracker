package backend.academy.linktracker.bot.handler;

import backend.academy.linktracker.bot.client.ScrapperClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StartCommandHandler extends AbstractCommandHandler {

    private static final String COMMAND = "/start";
    private static final String DESCRIPTION = "приветствие";

    private final ScrapperClient scrapperClient;

    public StartCommandHandler(ScrapperClient scrapperClient) {
        super(COMMAND, DESCRIPTION);
        this.scrapperClient = scrapperClient;
    }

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
        try {
            scrapperClient.registerChat(chatId);
        } catch (Exception e) {
            log.atDebug()
                    .setMessage("Chat registration skipped")
                    .addKeyValue("chatId", chatId)
                    .log();
        }
        return "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.";
    }
}
