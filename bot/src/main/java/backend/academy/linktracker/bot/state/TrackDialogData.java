package backend.academy.linktracker.bot.state;

import java.util.HashSet;
import java.util.Set;
import lombok.Setter;

public class TrackDialogData {
    @Setter
    private String url;

    private final Set<String> tags = new HashSet<>();
    private final Set<String> filters = new HashSet<>();

    public String getUrl() {
        return url;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void addTags(Set<String> newTags) {
        tags.addAll(newTags);
    }

    public Set<String> getFilters() {
        return filters;
    }

    public void addFilters(Set<String> newFilters) {
        tags.addAll(newFilters);
    }
}
