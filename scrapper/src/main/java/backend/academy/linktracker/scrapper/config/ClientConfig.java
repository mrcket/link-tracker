package backend.academy.linktracker.scrapper.config;

import backend.academy.linktracker.scrapper.client.GitHubApiClient;
import backend.academy.linktracker.scrapper.client.StackOverflowApiClient;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class ClientConfig {

    @Bean
    public GitHubApiClient gitHubApiClient(GithubProperties githubProperties) {
        RestClient restClient = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + githubProperties.getToken())
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github.v3+json")
                .build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(GitHubApiClient.class);
    }

    @Bean
    public StackOverflowApiClient stackOverflowApiClient() {
        RestClient restClient = RestClient.builder()
                .baseUrl("https://api.stackexchange.com/2.3")
                .build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(StackOverflowApiClient.class);
    }
}
