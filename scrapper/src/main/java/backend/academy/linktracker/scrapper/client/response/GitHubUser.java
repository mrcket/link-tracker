package backend.academy.linktracker.scrapper.client.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubUser(
        @JsonProperty("login") String login) {}
