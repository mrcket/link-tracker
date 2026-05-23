package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.handler.HelpCommandHandler;
import backend.academy.linktracker.bot.handler.StartCommandHandler;
import backend.academy.linktracker.bot.handler.UnknownCommandHandler;
import backend.academy.linktracker.bot.service.MessageHandlerService;
import backend.academy.linktracker.bot.state.StateManager;
import backend.academy.linktracker.bot.state.UserState;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.User;
import com.pengrad.telegrambot.request.SendMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageHandlerServiceTest {

    @Mock
    private TelegramBot telegramBot;

    @Mock
    private ScrapperClient scrapperClient;

    @Mock
    private StateManager stateManager;

    private MessageHandlerService messageHandlerService;

    @Captor
    private ArgumentCaptor<SendMessage> sendMessageCaptor;

    @BeforeEach
    void setUp() {
        lenient().when(stateManager.getState(any())).thenReturn(UserState.IDLE);

        var startHandler = new StartCommandHandler(scrapperClient);
        var helpHandler = new HelpCommandHandler(
            List.of(startHandler, new HelpCommandHandler(List.of()))
        );
        var unknownHandler = new UnknownCommandHandler();

        messageHandlerService = new MessageHandlerService(
            telegramBot,
            List.of(startHandler, helpHandler, unknownHandler),
            stateManager
        );
    }

    private Message createMessage(String text) {
        Message message = mock(Message.class);
        Chat chat = mock(Chat.class);
        User user = mock(User.class);

        lenient().when(message.text()).thenReturn(text);
        lenient().when(message.chat()).thenReturn(chat);
        lenient().when(chat.id()).thenReturn(12345L);
        lenient().when(message.from()).thenReturn(user);
        lenient().when(user.id()).thenReturn(67890L);

        return message;
    }

    @Test
    void shouldReplyWithWelcomeMessageOnStartCommand() {
        Message message = createMessage("/start");

        messageHandlerService.handleMessage(message);

        verify(telegramBot).execute(sendMessageCaptor.capture());
        SendMessage request = sendMessageCaptor.getValue();
        assertThat(request.getParameters().get("chat_id")).isEqualTo(12345L);
        assertThat(request.getParameters().get("text"))
            .isEqualTo("Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.");
    }

    @Test
    void shouldReplyWithHelpMessageOnHelpCommand() {
        Message message = createMessage("/help");

        messageHandlerService.handleMessage(message);

        verify(telegramBot).execute(sendMessageCaptor.capture());
        SendMessage request = sendMessageCaptor.getValue();
        assertThat(request.getParameters().get("chat_id")).isEqualTo(12345L);
        assertThat(request.getParameters().get("text"))
            .isEqualTo("""
                        Доступные команды:
                        /start - приветствие
                        /help  - список команд
                        """);
    }

    @Test
    void shouldReplyWithErrorMessageOnUnknownCommand() {
        Message message = createMessage("/unknown");

        messageHandlerService.handleMessage(message);

        verify(telegramBot).execute(sendMessageCaptor.capture());
        SendMessage request = sendMessageCaptor.getValue();
        assertThat(request.getParameters().get("chat_id")).isEqualTo(12345L);
        assertThat(request.getParameters().get("text"))
            .isEqualTo("Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.");
    }

    @Test
    void shouldIgnoreMessageWithNullText() {
        Message message = createMessage(null);

        messageHandlerService.handleMessage(message);

        verify(telegramBot, never()).execute(any(SendMessage.class));
    }

    @Test
    void shouldIgnoreNullMessage() {

        messageHandlerService.handleMessage(null);

        verify(telegramBot, never()).execute(any(SendMessage.class));
    }
}
