package backend.academy.linktracker.scrapper.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.common.dto.AddLinkRequest;
import backend.academy.linktracker.common.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import backend.academy.linktracker.scrapper.client.GitHubApiClient;
import backend.academy.linktracker.scrapper.client.StackOverflowApiClient;
import backend.academy.linktracker.scrapper.service.LinkCheckerScheduler;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@Transactional
@Rollback
class ScrapperControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private LinkCheckerScheduler linkCheckerScheduler;

    @MockitoBean
    private GitHubApiClient gitHubApiClient;

    @MockitoBean
    private StackOverflowApiClient stackOverflowApiClient;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void test3_1_addAndGetLink() throws Exception {
        long chatId = 1001L;

        mockMvc.perform(post("/tg-chat/" + chatId)).andExpect(status().isOk());

        AddLinkRequest addRequest = new AddLinkRequest("https://github.com/user/repo", Set.of("java"), Set.of());

        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", chatId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://github.com/user/repo"));

        mockMvc.perform(get("/links").header("Tg-Chat-Id", chatId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.links", hasSize(1)))
                .andExpect(jsonPath("$.links[0].url").value("https://github.com/user/repo"));
    }

    @Test
    void test3_2_addDuplicateLink_returns409() throws Exception {
        long chatId = 1002L;

        mockMvc.perform(post("/tg-chat/" + chatId)).andExpect(status().isOk());

        AddLinkRequest addRequest = new AddLinkRequest("https://github.com/dup/repo", Set.of(), Set.of());

        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", chatId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addRequest)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", chatId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addRequest)))
                .andExpect(status().isConflict());
    }

    @Test
    void test3_3_registerAlreadyRegisteredChat_returns409() throws Exception {
        long chatId = 1003L;

        mockMvc.perform(post("/tg-chat/" + chatId)).andExpect(status().isOk());
        mockMvc.perform(post("/tg-chat/" + chatId)).andExpect(status().isConflict());
    }

    @Test
    void test3_4_getLinksForUnregisteredChat_returns404() throws Exception {
        long chatId = 1004L;

        mockMvc.perform(get("/links").header("Tg-Chat-Id", chatId)).andExpect(status().isNotFound());
    }

    @Test
    void test3_5_removeLink_thenListIsEmpty() throws Exception {
        long chatId = 1005L;
        String url = "https://stackoverflow.com/questions/99999/test";

        mockMvc.perform(post("/tg-chat/" + chatId)).andExpect(status().isOk());

        AddLinkRequest addReq = new AddLinkRequest(url, Set.of(), Set.of());
        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", chatId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addReq)))
                .andExpect(status().isOk());

        RemoveLinkRequest removeReq = new RemoveLinkRequest(url);
        mockMvc.perform(delete("/links")
                        .header("Tg-Chat-Id", chatId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(removeReq)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/links").header("Tg-Chat-Id", chatId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.links", hasSize(0)));
    }

    @Test
    void test3_6_removeNonExistingLink_returns404() throws Exception {
        long chatId = 1006L;

        mockMvc.perform(post("/tg-chat/" + chatId)).andExpect(status().isOk());

        RemoveLinkRequest removeReq = new RemoveLinkRequest("https://github.com/nonexistent/repo");
        mockMvc.perform(delete("/links")
                        .header("Tg-Chat-Id", chatId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(removeReq)))
                .andExpect(status().isNotFound());
    }
}
