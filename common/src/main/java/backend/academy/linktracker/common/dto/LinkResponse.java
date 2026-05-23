package backend.academy.linktracker.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.Set;

@Getter
@Setter
@EqualsAndHashCode
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class LinkResponse {
    @JsonProperty("id")
    private Long id;

    @JsonProperty("url")
    private String url;

    @JsonProperty("tags")
    private Set<String> tags;

    @JsonProperty("filters")
    private Set<String> filters;

    public LinkResponse(String url, Set<String> tags) {
        this.url = url;
        this.tags = tags;
        this.filters = Set.of();
    }
}
