package backend.academy.linktracker.scrapper.client.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StackOverflowUser(
        @JsonProperty("display_name") String displayName) {}
