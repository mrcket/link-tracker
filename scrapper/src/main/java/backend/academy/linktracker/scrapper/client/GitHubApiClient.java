package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.client.response.GitHubRepoResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface GitHubApiClient {

    @GetExchange("/repos/{owner}/{repo}")
    GitHubRepoResponse getRepository(
        @PathVariable String owner,
        @PathVariable String repo
    );
}
