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
    void fetchLastUpdated_validResponse_returnsInstantFromLastActivityDate() {
        wireMock.stubFor(get(urlPathEqualTo("/questions/123456"))
                .withQueryParam("site", equalTo("stackoverflow"))
                .withQueryParam("key", equalTo("test-key"))
                .withQueryParam("access_token", equalTo("test-access-token"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                    {
                        "items": [
                            {
                                "question_id": 123456,
                                "last_activity_date": 1705312800
                            }
                        ]
                    }
                    """)));

        Optional<Instant> result = client.fetchLastUpdated("https://stackoverflow.com/questions/123456/test-question");

        assertThat(result).isPresent();
        assertThat(result.orElseThrow()).isEqualTo(Instant.ofEpochSecond(1705312800L));
    }

    @Test
    void fetchLastUpdated_emptyItemsArray_returnsEmpty() {
        wireMock.stubFor(get(urlPathEqualTo("/questions/999"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("{\"items\":[]}")));

        Optional<Instant> result = client.fetchLastUpdated("https://stackoverflow.com/questions/999/title");

        assertThat(result).isEmpty();
    }

    @Test
    void fetchLastUpdated_serverError_returnsEmpty() {
        wireMock.stubFor(
                get(urlPathEqualTo("/questions/111")).willReturn(aResponse().withStatus(500)));

        Optional<Instant> result = client.fetchLastUpdated("https://stackoverflow.com/questions/111/title");

        assertThat(result).isEmpty();
    }

    @Test
    void fetchLastUpdated_malformedJsonBody_returnsEmpty() {
        wireMock.stubFor(get(urlPathEqualTo("/questions/222"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("not json")));

        Optional<Instant> result = client.fetchLastUpdated("https://stackoverflow.com/questions/222/title");

        assertThat(result).isEmpty();
    }

    @Test
    void fetchLastUpdated_urlWithoutQuestionId_returnsEmpty() {
        Optional<Instant> result = client.fetchLastUpdated("https://stackoverflow.com/tags/java");

        assertThat(result).isEmpty();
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
