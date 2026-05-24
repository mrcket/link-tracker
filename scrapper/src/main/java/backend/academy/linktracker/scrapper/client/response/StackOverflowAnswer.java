package backend.academy.linktracker.scrapper.client.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StackOverflowAnswer(
        @JsonProperty("answer_id") long answerId,
        @JsonProperty("owner") StackOverflowUser owner,
        @JsonProperty("creation_date") long creationDate,
        @JsonProperty("body") String body) {}
