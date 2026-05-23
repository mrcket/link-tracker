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

    // Используем конструктор с внедрением StateManager.
    // Предполагается, что AbstractCommandHandler имеет конструктор с (String command, String description).
    protected CancelCommandHandler(StateManager stateManager) {
        super(COMMAND, DESCRIPTION);
        this.stateManager = stateManager;
    }

    @Override
    public boolean supports(String command) {
        // Поддерживаем команду /cancel (регистронезависимо)
        return COMMAND.equalsIgnoreCase(command);
    }

    @Override
    public String handle(Long chatId, String args) {
        // Очищаем состояние диалога, если оно есть
        stateManager.clear(chatId);
        log.atInfo()
            .addKeyValue("chatId", chatId)
            .log("Dialog cancelled");

        return "❌ Действие отменено. Можете начать новую команду.";
    }
}
