package backend.academy.linktracker.scrapper.client.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;

public record GitHubIssueResponse(
        @JsonProperty("id") long id,
        @JsonProperty("title") String title,
        @JsonProperty("user") GitHubUser user,
        @JsonProperty("created_at") OffsetDateTime createdAt,
        @JsonProperty("body") String body,
        @JsonProperty("pull_request") Object pullRequest) {

    public boolean isPullRequest() {
        return pullRequest != null;
    }
}
