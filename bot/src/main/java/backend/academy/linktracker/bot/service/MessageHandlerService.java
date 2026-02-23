package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.handler.CommandHandler;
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

        Optional<CommandHandler> handler = commandHandlers.stream()
            .filter(h -> h.supports(text))
            .findFirst();

        String response = handler
            .map(h -> h.handle(chatId, text))
            .orElse("Ошибка: не удалось обработать команду.");

        sendMessage(chatId, response);
    }

    private void sendMessage(Long chatId, String text) {
        try {
            telegramBot.execute(new SendMessage(chatId, text));
            log.atDebug()
                .setMessage("Message sent")
                .addKeyValue("chatId", chatId)
                .addKeyValue("text", text)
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
