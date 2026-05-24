package backend.academy.linktracker.scrapper.client.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record StackOverflowApiResponse(
        @JsonProperty("items") List<StackOverflowItem> items) {}
