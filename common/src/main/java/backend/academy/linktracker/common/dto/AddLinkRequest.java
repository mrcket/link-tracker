package backend.academy.linktracker.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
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
public class AddLinkRequest {
    @NotBlank
    @JsonProperty("link")
    private String link;

    @JsonProperty("tags")
    private Set<String> tags;

    @JsonProperty("filters")
    private Set<String> filters;
}
