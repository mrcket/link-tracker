package backend.academy.linktracker.bot.handler;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.exception.ChatNotFoundException;
import backend.academy.linktracker.bot.exception.ScrapperUnavailableException;
import backend.academy.linktracker.common.dto.LinkResponse;
import backend.academy.linktracker.common.dto.ListLinksResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListCommandHandlerTest {

    @Mock
    private ScrapperClient scrapperClient;

    private ListCommandHandler handler;

    @BeforeEach
    void setUp() {
        handler = new ListCommandHandler(scrapperClient);
    }

    @Test
    void handle_hasSubscriptions_returnsFormattedList() {
        long chatId = 100L;
        List<LinkResponse> links = List.of(
            new LinkResponse(1L, "https://github.com/user/repo", Set.of("java"), Set.of()),
            new LinkResponse(2L, "https://stackoverflow.com/questions/123/q", Set.of(), Set.of())
        );
        when(scrapperClient.getLinks(eq(chatId), isNull()))
            .thenReturn(new ListLinksResponse(links));

        String response = handler.handle(chatId, "");

        assertThat(response).contains("github.com/user/repo");
        assertThat(response).contains("stackoverflow.com/questions/123/q");
        assertThat(response).contains("java");
    }

    @Test
    void handle_emptyList_returnsSpecialMessage() {
        long chatId = 200L;
        when(scrapperClient.getLinks(eq(chatId), isNull()))
            .thenReturn(new ListLinksResponse(List.of()));

        String response = handler.handle(chatId, "");

        assertThat(response).contains("нет отслеживаемых ссылок");
    }

    @Test
    void handle_withTagFilter_returnsFilteredList() {
        long chatId = 300L;
        List<LinkResponse> links = List.of(
            new LinkResponse(1L, "https://github.com/user/repo", Set.of("java"), Set.of())
        );
        when(scrapperClient.getLinks(eq(chatId), eq("java")))
            .thenReturn(new ListLinksResponse(links));

        String response = handler.handle(chatId, "java");

        assertThat(response).contains("github.com/user/repo");
    }

    @Test
    void handle_withTagFilterNoMatches_returnsTagSpecificEmptyMessage() {
        long chatId = 400L;
        when(scrapperClient.getLinks(eq(chatId), eq("python")))
            .thenReturn(new ListLinksResponse(List.of()));

        String response = handler.handle(chatId, "python");

        assertThat(response).contains("python");
        assertThat(response).containsIgnoringCase("нет отслеживаемых ссылок");
    }

    @Test
    void handle_chatNotRegistered_returnsRegistrationError() {
        long chatId = 500L;
        when(scrapperClient.getLinks(eq(chatId), isNull()))
            .thenThrow(new ChatNotFoundException("not registered"));

        String response = handler.handle(chatId, "");

        assertThat(response).contains("не зарегистрирован");
    }

    @Test
    void handle_scrapperUnavailable_returnsUnavailableError() {
        long chatId = 600L;
        when(scrapperClient.getLinks(eq(chatId), isNull()))
            .thenThrow(new ScrapperUnavailableException("scrapper is down"));

        String response = handler.handle(chatId, "");

        assertThat(response).contains("недоступен");
    }
}
