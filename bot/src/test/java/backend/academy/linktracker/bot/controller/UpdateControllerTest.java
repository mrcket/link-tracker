package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.common.dto.LinkUpdate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pengrad.telegrambot.TelegramBot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UpdateControllerTest {

    @Mock
    private TelegramBot telegramBot;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new UpdateController(telegramBot)).build();
    }

    @Test
    void postUpdates_validRequest_returns200AndSendsMessages() throws Exception {
        LinkUpdate update = new LinkUpdate(
            1L,
            "https://github.com/user/repo",
            "Обнаружено обновление",
            List.of(111L, 222L)
        );

        mockMvc.perform(post("/updates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(update)))
            .andExpect(status().isOk());

        verify(telegramBot, times(2)).execute(any());
    }

    @Test
    void postUpdates_emptyChatIdList_returns200WithoutSendingMessages() throws Exception {
        LinkUpdate update = new LinkUpdate(
            2L,
            "https://github.com/user/repo",
            "Обнаружено обновление",
            List.of()
        );

        mockMvc.perform(post("/updates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(update)))
            .andExpect(status().isOk());

        verify(telegramBot, times(0)).execute(any());
    }

    @Test
    void postUpdates_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/updates")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{not valid json}"))
            .andExpect(status().isBadRequest());
    }
}
