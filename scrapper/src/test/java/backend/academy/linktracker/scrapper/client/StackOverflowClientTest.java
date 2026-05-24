package backend.academy.linktracker.scrapper.client;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

class StackOverflowClientTest {

    private WireMockServer wireMock;
    private StackOverflowClient client;

    @BeforeEach
    void setUp() {
        wireMock = new WireMockServer(WireMockConfiguration.options().dynamicPort());
        wireMock.start();

        RestClient restClient = RestClient.builder()
                .baseUrl("http://localhost:" + wireMock.port())
                .build();
        StackOverflowApiClient apiClient = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(StackOverflowApiClient.class);

        StackoverflowProperties properties = new StackoverflowProperties();
        properties.setKey("test-key");
        properties.setAccessToken("test-access-token");

        client = new StackOverflowClient(apiClient, properties);
    }

    @AfterEach
    void tearDown() {
        wireMock.stop();
    }

    @Test
    void fetchUpdate_newAnswer_returnsUpdateDetails() {
        wireMock.stubFor(get(urlPathEqualTo("/questions/123456"))
                .withQueryParam("site", equalTo("stackoverflow"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                    {"items":[{"question_id":123456,"last_activity_date":1705312800,
                      "title":"How do I do X?"}]}
                    """)));

        wireMock.stubFor(get(urlPathEqualTo("/questions/123456/answers"))
                .withQueryParam("site", equalTo("stackoverflow"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                    {"items":[{"answer_id":789,"owner":{"display_name":"answerer"},
                      "creation_date":1705312800,"body":"This is the answer."}]}
                    """)));

        Optional<LinkUpdateDetails> result =
                client.fetchUpdate("https://stackoverflow.com/questions/123456/how-do-i-do-x");

        assertThat(result).isPresent();
        assertThat(result.get().updatedAt()).isEqualTo(Instant.ofEpochSecond(1705312800L));
        assertThat(result.get().description()).contains("[Новый ответ]");
        assertThat(result.get().description()).contains("How do I do X?");
        assertThat(result.get().description()).contains("answerer");
        assertThat(result.get().description()).contains("This is the answer.");
    }

    @Test
    void fetchUpdate_noAnswers_returnsEmpty() {
        wireMock.stubFor(get(urlPathEqualTo("/questions/999"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                    {"items":[{"question_id":999,"last_activity_date":1000,"title":"Q"}]}
                    """)));

        wireMock.stubFor(get(urlPathEqualTo("/questions/999/answers"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("{\"items\":[]}")));

        Optional<LinkUpdateDetails> result =
                client.fetchUpdate("https://stackoverflow.com/questions/999/title");

        assertThat(result).isEmpty();
    }

    @Test
    void fetchUpdate_questionNotFound_returnsEmpty() {
        wireMock.stubFor(get(urlPathEqualTo("/questions/111"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("{\"items\":[]}")));

        Optional<LinkUpdateDetails> result =
                client.fetchUpdate("https://stackoverflow.com/questions/111/title");

        assertThat(result).isEmpty();
    }

    @Test
    void fetchUpdate_serverError_returnsEmpty() {
        wireMock.stubFor(get(urlPathEqualTo("/questions/222"))
                .willReturn(aResponse().withStatus(500)));

        Optional<LinkUpdateDetails> result =
                client.fetchUpdate("https://stackoverflow.com/questions/222/title");

        assertThat(result).isEmpty();
    }

    @Test
    void fetchUpdate_urlWithoutQuestionId_returnsEmpty() {
        Optional<LinkUpdateDetails> result = client.fetchUpdate("https://stackoverflow.com/tags/java");

        assertThat(result).isEmpty();
    }

    @Test
    void fetchUpdate_answerBodyLongerThan200Chars_previewTruncated() {
        String longBody = "X".repeat(500);
        wireMock.stubFor(get(urlPathEqualTo("/questions/333"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                    {"items":[{"question_id":333,"last_activity_date":100,"title":"Q?"}]}
                    """)));

        wireMock.stubFor(get(urlPathEqualTo("/questions/333/answers"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(String.format("""
                    {"items":[{"answer_id":1,"owner":{"display_name":"u"},
                      "creation_date":100,"body":"%s"}]}
                    """, longBody))));

        Optional<LinkUpdateDetails> result =
                client.fetchUpdate("https://stackoverflow.com/questions/333/q");

        assertThat(result).isPresent();
        assertThat(result.get().description()).contains("X".repeat(200));
        assertThat(result.get().description()).doesNotContain("X".repeat(201));
    }

    @Test
    void supports_stackoverflowUrl_returnsTrue() {
        assertThat(client.supports("https://stackoverflow.com/questions/123/q")).isTrue();
    }

    @Test
    void supports_nonStackoverflowUrl_returnsFalse() {
        assertThat(client.supports("https://github.com/user/repo")).isFalse();
    }
}
