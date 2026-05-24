package backend.academy.linktracker.scrapper.repository.orm.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@NoArgsConstructor
public class SubscriptionEntity {

    @EmbeddedId
    private SubscriptionId id;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "subscription_tags",
            joinColumns = {
                @JoinColumn(name = "chat_id", referencedColumnName = "chat_id"),
                @JoinColumn(name = "link_id", referencedColumnName = "link_id")
            })
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "subscription_filters",
            joinColumns = {
                @JoinColumn(name = "chat_id", referencedColumnName = "chat_id"),
                @JoinColumn(name = "link_id", referencedColumnName = "link_id")
            })
    @Column(name = "filter")
    private Set<String> filters = new HashSet<>();

    public SubscriptionEntity(long chatId, long linkId, Set<String> tags, Set<String> filters) {
        this.id = new SubscriptionId(chatId, linkId);
        this.tags = new HashSet<>(tags);
        this.filters = new HashSet<>(filters);
    }
}
