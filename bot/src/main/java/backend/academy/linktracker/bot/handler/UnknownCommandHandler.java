package backend.academy.linktracker.bot.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UnknownCommandHandler extends AbstractCommandHandler {

    private static final String COMMAND = "";
    private static final String DESCRIPTION = "";

    public UnknownCommandHandler() {
        super(COMMAND, DESCRIPTION);
    }

    @Override
    public boolean supports(String command) {
        return true;
    }

    @Override
    public String handle(Long chatId, String args) {
        log.atWarn()
                .setMessage("Unknown command received")
                .addKeyValue("chatId", chatId)
                .addKeyValue("command", args)
                .log();
        return "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.";
    }
}
