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
    void fetchUpdate_newIssue_returnsUpdateDetails() {
        wireMock.stubFor(get(urlPathEqualTo("/repos/user/repo/issues"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                    [
                      {
                        "id": 1,
                        "title": "Found a bug",
                        "user": {"login": "octocat"},
                        "created_at": "2024-01-15T10:00:00Z",
                        "body": "I am having a problem with this.",
                        "pull_request": null
                      }
                    ]
                    """)));

        Optional<LinkUpdateDetails> result = client.fetchUpdate("https://github.com/user/repo");

        assertThat(result).isPresent();
        assertThat(result.orElseThrow().updatedAt()).isEqualTo(Instant.parse("2024-01-15T10:00:00Z"));
        assertThat(result.orElseThrow().description()).contains("[Новый Issue]");
        assertThat(result.orElseThrow().description()).contains("Found a bug");
        assertThat(result.orElseThrow().description()).contains("octocat");
    }

    @Test
    void fetchUpdate_newPullRequest_returnsUpdateDetailsWithPRType() {
        wireMock.stubFor(get(urlPathEqualTo("/repos/user/repo/issues"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                    [
                      {
                        "id": 2,
                        "title": "Add new feature",
                        "user": {"login": "devuser"},
                        "created_at": "2024-02-10T08:00:00Z",
                        "body": "This PR adds new functionality.",
                        "pull_request": {"url": "https://api.github.com/repos/user/repo/pulls/2"}
                      }
                    ]
                    """)));

        Optional<LinkUpdateDetails> result = client.fetchUpdate("https://github.com/user/repo");

        assertThat(result).isPresent();
        assertThat(result.orElseThrow().description()).contains("[Новый PR]");
        assertThat(result.orElseThrow().description()).contains("Add new feature");
        assertThat(result.orElseThrow().description()).contains("devuser");
    }

    @Test
    void fetchUpdate_emptyIssuesList_returnsEmpty() {
        wireMock.stubFor(get(urlPathEqualTo("/repos/user/repo/issues"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("[]")));

        Optional<LinkUpdateDetails> result = client.fetchUpdate("https://github.com/user/repo");

        assertThat(result).isEmpty();
    }

    @Test
    void fetchUpdate_notFoundResponse_returnsEmpty() {
        wireMock.stubFor(get(urlPathEqualTo("/repos/user/nonexistent/issues"))
                .willReturn(aResponse().withStatus(404)));

        Optional<LinkUpdateDetails> result = client.fetchUpdate("https://github.com/user/nonexistent");

        assertThat(result).isEmpty();
    }

    @Test
    void fetchUpdate_serverError_returnsEmpty() {
        wireMock.stubFor(get(urlPathEqualTo("/repos/user/repo/issues"))
                .willReturn(aResponse().withStatus(500)));

        Optional<LinkUpdateDetails> result = client.fetchUpdate("https://github.com/user/repo");

        assertThat(result).isEmpty();
    }

    @Test
    void fetchUpdate_urlWithoutOwnerRepo_returnsEmpty() {
        Optional<LinkUpdateDetails> result = client.fetchUpdate("https://github.com/only-owner");

        assertThat(result).isEmpty();
    }

    @Test
    void fetchUpdate_bodyLongerThan200Chars_previewTruncatedTo200() {
        String longBody = "A".repeat(500);
        wireMock.stubFor(get(urlPathEqualTo("/repos/user/repo/issues"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(String.format("""
                    [{"id":1,"title":"Bug","user":{"login":"u"},"created_at":"2024-01-01T00:00:00Z",
                      "body":"%s","pull_request":null}]
                    """, longBody))));

        Optional<LinkUpdateDetails> result = client.fetchUpdate("https://github.com/user/repo");

        assertThat(result).isPresent();
        String preview = result.orElseThrow().description();
        assertThat(preview).contains("A".repeat(200));
        assertThat(preview).doesNotContain("A".repeat(201));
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
