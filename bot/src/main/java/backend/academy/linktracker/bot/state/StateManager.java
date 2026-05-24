package backend.academy.linktracker.bot.state;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class StateManager {
    private final Map<Long, UserState> userStates = new ConcurrentHashMap<>();
    private final Map<Long, TrackDialogData> dialogData = new ConcurrentHashMap<>();

    public void setState(Long chatId, UserState state) {
        userStates.put(chatId, state);
    }

    public UserState getState(Long chatId) {
        return userStates.getOrDefault(chatId, UserState.IDLE);
    }

    public void clear(Long chatId) {
        userStates.remove(chatId);
        dialogData.remove(chatId);
    }

    public TrackDialogData getData(Long chatId) {
        return dialogData.computeIfAbsent(chatId, k -> new TrackDialogData());
    }

    public void saveData(Long chatId, TrackDialogData data) {
        dialogData.put(chatId, data);
    }
}
