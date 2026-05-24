package backend.academy.linktracker.scrapper.client.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StackOverflowItem(
        @JsonProperty("question_id") long questionId,
        @JsonProperty("last_activity_date") long lastActivityDate,
        @JsonProperty("title") String title) {}
