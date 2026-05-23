package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.handler.CommandHandler;
import backend.academy.linktracker.bot.handler.TrackCommandHandler;
import backend.academy.linktracker.bot.state.StateManager;
import backend.academy.linktracker.bot.state.UserState;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageHandlerService {

    private final TelegramBot telegramBot;
    private final List<CommandHandler> commandHandlers;
    private final StateManager stateManager;

    public void handleMessage(Message message) {
        if (message == null || message.text() == null) {
            return;
        }

        Long chatId = message.chat().id();
        String text = message.text().trim();

        log.atInfo()
            .setMessage("Received message")
            .addKeyValue("chatId", chatId)
            .addKeyValue("text", text)
            .addKeyValue("userId", message.from().id())
            .log();

        // Split into command (first token) and args (rest)
        String[] parts = text.split("\\s+", 2);
        String command = parts[0];
        String args = parts.length > 1 ? parts[1] : "";

        UserState state = stateManager.getState(chatId);
        if (state != UserState.IDLE) {
            if (!command.startsWith("/")) {
                // Continue active dialog with the typed text
                Optional<TrackCommandHandler> dialogHandler = commandHandlers.stream()
                    .filter(h -> h instanceof TrackCommandHandler)
                    .map(h -> (TrackCommandHandler) h)
                    .findFirst();
                String response = dialogHandler
                    .map(h -> h.continueDialog(chatId, text))
                    .orElse("Произошла ошибка состояния. Попробуйте /cancel");
                sendMessage(chatId, response);
                return;
            } else {
                // Any command received while in dialog cancels the tracking process
                stateManager.clear(chatId);
            }
        }

        // Normal command routing
        String response = commandHandlers.stream()
            .filter(h -> h.supports(command))
            .findFirst()
            .map(h -> h.handle(chatId, args))
            .orElse("Ошибка: не удалось обработать команду.");

        sendMessage(chatId, response);
    }

    private void sendMessage(Long chatId, String text) {
        try {
            telegramBot.execute(new SendMessage(chatId.longValue(), text));
            log.atDebug()
                .setMessage("Message sent")
                .addKeyValue("chatId", chatId)
                .log();
        } catch (Exception e) {
            log.atError()
                .setMessage("Failed to send message")
                .addKeyValue("chatId", chatId)
                .setCause(e)
                .log();
        }
    }
}
