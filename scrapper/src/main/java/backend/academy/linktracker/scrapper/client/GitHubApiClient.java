package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.client.response.GitHubIssueResponse;
import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface GitHubApiClient {

    @GetExchange("/repos/{owner}/{repo}/issues")
    List<GitHubIssueResponse> getLatestIssues(
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam String state,
            @RequestParam String sort,
            @RequestParam String direction,
            @RequestParam("per_page") int perPage);
}
