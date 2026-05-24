package backend.academy.linktracker.scrapper.client;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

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

class GitHubClientTest {

    private WireMockServer wireMock;
    private GitHubClient client;

    @BeforeEach
    void setUp() {
        wireMock = new WireMockServer(WireMockConfiguration.options().dynamicPort());
        wireMock.start();

        RestClient restClient = RestClient.builder()
                .baseUrl("http://localhost:" + wireMock.port())
                .build();
        GitHubApiClient apiClient = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(GitHubApiClient.class);

        client = new GitHubClient(apiClient);
    }

    @AfterEach
    void tearDown() {
        wireMock.stop();
    }

    @Test
    void fetchLastUpdated_validResponse_returnsMaxOfPushedAndUpdated() {
        wireMock.stubFor(get(urlPathEqualTo("/repos/user/repo"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                    {
                        "pushed_at": "2024-01-15T10:00:00Z",
                        "updated_at": "2024-01-14T10:00:00Z"
                    }
                    """)));

        Optional<Instant> result = client.fetchLastUpdated("https://github.com/user/repo");

        assertThat(result).isPresent();
        assertThat(result.orElseThrow()).isEqualTo(Instant.parse("2024-01-15T10:00:00Z"));
    }

    @Test
    void fetchLastUpdated_updatedAtIsNewer_returnsUpdatedAt() {
        wireMock.stubFor(get(urlPathEqualTo("/repos/user/repo"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                    {
                        "pushed_at": "2024-01-14T10:00:00Z",
                        "updated_at": "2024-01-15T10:00:00Z"
                    }
                    """)));

        Optional<Instant> result = client.fetchLastUpdated("https://github.com/user/repo");

        assertThat(result).isPresent();
        assertThat(result.orElseThrow()).isEqualTo(Instant.parse("2024-01-15T10:00:00Z"));
    }

    @Test
    void fetchLastUpdated_notFoundResponse_returnsEmpty() {
        wireMock.stubFor(get(urlPathEqualTo("/repos/user/nonexistent"))
                .willReturn(aResponse().withStatus(404)));

        Optional<Instant> result = client.fetchLastUpdated("https://github.com/user/nonexistent");

        assertThat(result).isEmpty();
    }

    @Test
    void fetchLastUpdated_serverError_returnsEmpty() {
        wireMock.stubFor(
                get(urlPathEqualTo("/repos/user/repo")).willReturn(aResponse().withStatus(500)));

        Optional<Instant> result = client.fetchLastUpdated("https://github.com/user/repo");

        assertThat(result).isEmpty();
    }

    @Test
    void fetchLastUpdated_malformedJsonBody_returnsEmpty() {
        wireMock.stubFor(get(urlPathEqualTo("/repos/user/repo"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("not json at all")));

        Optional<Instant> result = client.fetchLastUpdated("https://github.com/user/repo");

        assertThat(result).isEmpty();
    }

    @Test
    void fetchLastUpdated_urlWithoutOwnerRepo_returnsEmpty() {
        Optional<Instant> result = client.fetchLastUpdated("https://github.com/only-owner");

        assertThat(result).isEmpty();
    }

    @Test
    void supports_githubUrl_returnsTrue() {
        assertThat(client.supports("https://github.com/user/repo")).isTrue();
    }

    @Test
    void supports_nonGithubUrl_returnsFalse() {
        assertThat(client.supports("https://stackoverflow.com/questions/123")).isFalse();
    }
}
