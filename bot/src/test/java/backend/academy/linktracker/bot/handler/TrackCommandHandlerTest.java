package backend.academy.linktracker.bot.handler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.exception.ChatNotFoundException;
import backend.academy.linktracker.bot.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.bot.state.StateManager;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.common.dto.AddLinkRequest;
import backend.academy.linktracker.common.dto.LinkResponse;
import backend.academy.linktracker.common.util.UrlNormalizer;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrackCommandHandlerTest {

    @Mock
    private ScrapperClient scrapperClient;

    private StateManager stateManager;
    private TrackCommandHandler handler;

    @BeforeEach
    void setUp() {
        stateManager = new StateManager();
        handler = new TrackCommandHandler(stateManager, scrapperClient, new UrlNormalizer());
    }

    @Test
    void handle_setsAwaitingUrlStateAndReturnsPrompt() {
        String response = handler.handle(1L, "");

        assertThat(stateManager.getState(1L)).isEqualTo(UserState.AWAITING_URL);
        assertThat(response).contains("Введите ссылку");
    }

    @Test
    void continueDialog_invalidUrl_returnsErrorAndStaysInAwaitingUrl() {
        long chatId = 10L;
        stateManager.setState(chatId, UserState.AWAITING_URL);
        stateManager.getData(chatId);

        String response = handler.continueDialog(chatId, "not-a-url");

        assertThat(response).contains("Некорректный URL");
        assertThat(stateManager.getState(chatId)).isEqualTo(UserState.AWAITING_URL);
    }

    @Test
    void continueDialog_validUrl_movesToAwaitingTagsState() {
        long chatId = 20L;
        stateManager.setState(chatId, UserState.AWAITING_URL);
        stateManager.getData(chatId);

        handler.continueDialog(chatId, "https://github.com/user/repo");

        assertThat(stateManager.getState(chatId)).isEqualTo(UserState.AWAITING_TAGS);
    }

    @Test
    void continueDialog_validUrlThenTags_addsLinkSuccessfullyAndClearsState() {
        long chatId = 30L;
        String url = "https://github.com/user/repo";
        when(scrapperClient.addLink(eq(chatId), any(AddLinkRequest.class)))
                .thenReturn(new LinkResponse(1L, url, Set.of("java"), Set.of()));

        stateManager.setState(chatId, UserState.AWAITING_URL);
        stateManager.getData(chatId);
        handler.continueDialog(chatId, url);

        String response = handler.continueDialog(chatId, "java");

        assertThat(response).contains("успешно добавлена");
        assertThat(response).contains(url);
        assertThat(stateManager.getState(chatId)).isEqualTo(UserState.IDLE);
        verify(scrapperClient).addLink(eq(chatId), any(AddLinkRequest.class));
    }

    @Test
    void continueDialog_validUrlThenSkip_addsLinkWithEmptyTagsAndClearsState() {
        long chatId = 40L;
        String url = "https://stackoverflow.com/questions/123456/test";
        when(scrapperClient.addLink(eq(chatId), any(AddLinkRequest.class)))
                .thenReturn(new LinkResponse(2L, url, Set.of(), Set.of()));

        stateManager.setState(chatId, UserState.AWAITING_URL);
        stateManager.getData(chatId);
        handler.continueDialog(chatId, url);

        String response = handler.continueDialog(chatId, "/skip");

        assertThat(response).contains("успешно добавлена");
        assertThat(stateManager.getState(chatId)).isEqualTo(UserState.IDLE);
    }

    @Test
    void continueDialog_linkAlreadyTracked_returnsWarningAndClearsState() {
        long chatId = 50L;
        String url = "https://github.com/user/repo";
        doThrow(new LinkAlreadyTrackedException(url)).when(scrapperClient).addLink(eq(chatId), any());

        stateManager.setState(chatId, UserState.AWAITING_URL);
        stateManager.getData(chatId);
        handler.continueDialog(chatId, url);

        String response = handler.continueDialog(chatId, "/skip");

        assertThat(response).contains("уже отслеживается");
        assertThat(stateManager.getState(chatId)).isEqualTo(UserState.IDLE);
    }

    @Test
    void continueDialog_chatNotRegistered_returnsRegistrationErrorAndClearsState() {
        long chatId = 60L;
        String url = "https://github.com/user/repo";
        doThrow(new ChatNotFoundException("not registered"))
                .when(scrapperClient)
                .addLink(eq(chatId), any());

        stateManager.setState(chatId, UserState.AWAITING_URL);
        stateManager.getData(chatId);
        handler.continueDialog(chatId, url);

        String response = handler.continueDialog(chatId, "/skip");

        assertThat(response).contains("не зарегистрирован");
        assertThat(stateManager.getState(chatId)).isEqualTo(UserState.IDLE);
    }
}
