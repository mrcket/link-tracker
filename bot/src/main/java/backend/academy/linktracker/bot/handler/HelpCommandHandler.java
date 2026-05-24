package backend.academy.linktracker.bot.handler;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class HelpCommandHandler extends AbstractCommandHandler {

    private static final String COMMAND = "/help";
    private static final String DESCRIPTION = "список команд";

    @Autowired
    private List<AbstractCommandHandler> allHandlers;

    protected HelpCommandHandler() {
        super(COMMAND, DESCRIPTION);
    }

    public HelpCommandHandler(List<AbstractCommandHandler> allHandlers) {
        super(COMMAND, DESCRIPTION);
        this.allHandlers = allHandlers;
    }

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
        return buildHelpMessage();
    }

    private String buildHelpMessage() {
        int maxLen = allHandlers.stream()
                .filter(h -> !h.getCommand().isBlank())
                .mapToInt(h -> h.getCommand().length())
                .max()
                .orElse(0);
        StringBuilder sb = new StringBuilder("Доступные команды:\n");
        allHandlers.stream()
                .filter(h -> !h.getCommand().isBlank())
                .forEach(h -> sb.append(String.format("%-" + maxLen + "s - %s\n", h.getCommand(), h.getDescription())));
        return sb.toString();
    }
}
