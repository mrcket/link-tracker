package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.repository.TagRepository;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "app.access-type", havingValue = "SQL", matchIfMissing = true)
@RequiredArgsConstructor
public class SqlTagRepository implements TagRepository {

    private final NamedParameterJdbcTemplate jdbc;

    @Override
    public Set<String> findBySubscription(long chatId, long linkId) {
        return new HashSet<>(jdbc.queryForList(
                "SELECT tag FROM subscription_tags WHERE chat_id = :chatId AND link_id = :linkId",
                Map.of("chatId", chatId, "linkId", linkId),
                String.class));
    }

    @Override
    public void add(long chatId, long linkId, String tag) {
        jdbc.update(
                "INSERT INTO subscription_tags (chat_id, link_id, tag) VALUES (:chatId, :linkId, :tag)"
                        + " ON CONFLICT DO NOTHING",
                Map.of("chatId", chatId, "linkId", linkId, "tag", tag));
    }

    @Override
    public void remove(long chatId, long linkId, String tag) {
        jdbc.update(
                "DELETE FROM subscription_tags WHERE chat_id = :chatId AND link_id = :linkId AND tag = :tag",
                Map.of("chatId", chatId, "linkId", linkId, "tag", tag));
    }

    @Override
    public void removeAll(long chatId, long linkId) {
        jdbc.update(
                "DELETE FROM subscription_tags WHERE chat_id = :chatId AND link_id = :linkId",
                Map.of("chatId", chatId, "linkId", linkId));
    }
}
