package backend.academy.linktracker.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@EqualsAndHashCode
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ListLinksResponse {
    @JsonProperty("links")
    private List<LinkResponse> links;

    @JsonProperty("size")
    private int size;

    public ListLinksResponse(List<LinkResponse> links) {
        this.links = links;
        this.size = links != null ? links.size() : 0;
    }
}
