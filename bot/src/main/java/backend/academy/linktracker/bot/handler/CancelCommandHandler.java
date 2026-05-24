package backend.academy.linktracker.bot.handler;

import backend.academy.linktracker.bot.state.StateManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CancelCommandHandler extends AbstractCommandHandler {
    private static final String COMMAND = "/cancel";
    private static final String DESCRIPTION = "прервать текущий процесс (диалог /track)";

    private final StateManager stateManager;

    protected CancelCommandHandler(StateManager stateManager) {
        super(COMMAND, DESCRIPTION);
        this.stateManager = stateManager;
    }

    @Override
    public boolean supports(String command) {
        return COMMAND.equalsIgnoreCase(command);
    }

    @Override
    public String handle(Long chatId, String args) {
        stateManager.clear(chatId);
        log.atInfo().addKeyValue("chatId", chatId).log("Dialog cancelled");

        return "❌ Действие отменено. Можете начать новую команду.";
    }
}
