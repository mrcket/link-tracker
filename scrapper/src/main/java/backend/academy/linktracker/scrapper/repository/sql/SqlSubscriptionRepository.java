package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@ConditionalOnProperty(name = "app.access-type", havingValue = "SQL", matchIfMissing = true)
@RequiredArgsConstructor
public class SqlSubscriptionRepository implements SubscriptionRepository {

    private final NamedParameterJdbcTemplate jdbc;

    @Override
    @Transactional
    public void add(long chatId, long linkId, Set<String> tags, Set<String> filters) {
        jdbc.update(
                "INSERT INTO subscriptions (chat_id, link_id) VALUES (:chatId, :linkId)",
                Map.of("chatId", chatId, "linkId", linkId));
        for (String tag : tags) {
            jdbc.update(
                    "INSERT INTO subscription_tags (chat_id, link_id, tag) VALUES (:chatId, :linkId, :tag)"
                            + " ON CONFLICT DO NOTHING",
                    Map.of("chatId", chatId, "linkId", linkId, "tag", tag));
        }
        for (String filter : filters) {
            jdbc.update(
                    "INSERT INTO subscription_filters (chat_id, link_id, filter) VALUES (:chatId, :linkId, :filter)"
                            + " ON CONFLICT DO NOTHING",
                    Map.of("chatId", chatId, "linkId", linkId, "filter", filter));
        }
    }

    @Override
    @Transactional
    public void remove(long chatId, long linkId) {
        jdbc.update(
                "DELETE FROM subscriptions WHERE chat_id = :chatId AND link_id = :linkId",
                Map.of("chatId", chatId, "linkId", linkId));
    }

    @Override
    public boolean exists(long chatId, long linkId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM subscriptions WHERE chat_id = :chatId AND link_id = :linkId",
                Map.of("chatId", chatId, "linkId", linkId),
                Integer.class);
        return count != null && count > 0;
    }

    @Override
    public List<SubscriptionRecord> findByChatId(long chatId) {
        List<Long> linkIds = jdbc.queryForList(
                "SELECT link_id FROM subscriptions WHERE chat_id = :chatId",
                Map.of("chatId", chatId),
                Long.class);
        return buildRecords(chatId, linkIds);
    }

    @Override
    public List<SubscriptionRecord> findByChatIdAndTag(long chatId, String tag) {
        List<Long> linkIds = jdbc.queryForList(
                "SELECT s.link_id FROM subscriptions s"
                        + " JOIN subscription_tags st ON s.chat_id = st.chat_id AND s.link_id = st.link_id"
                        + " WHERE s.chat_id = :chatId AND st.tag = :tag",
                Map.of("chatId", chatId, "tag", tag),
                Long.class);
        return buildRecords(chatId, linkIds);
    }

    @Override
    public List<Long> findChatIdsByLinkId(long linkId) {
        return jdbc.queryForList(
                "SELECT chat_id FROM subscriptions WHERE link_id = :linkId",
                Map.of("linkId", linkId),
                Long.class);
    }

    private List<SubscriptionRecord> buildRecords(long chatId, List<Long> linkIds) {
        return linkIds.stream()
                .map(linkId -> {
                    Set<String> tags = new HashSet<>(jdbc.queryForList(
                            "SELECT tag FROM subscription_tags WHERE chat_id = :chatId AND link_id = :linkId",
                            Map.of("chatId", chatId, "linkId", linkId),
                            String.class));
                    Set<String> filters = new HashSet<>(jdbc.queryForList(
                            "SELECT filter FROM subscription_filters WHERE chat_id = :chatId AND link_id = :linkId",
                            Map.of("chatId", chatId, "linkId", linkId),
                            String.class));
                    return new SubscriptionRecord(linkId, tags, filters);
                })
                .toList();
    }
}
