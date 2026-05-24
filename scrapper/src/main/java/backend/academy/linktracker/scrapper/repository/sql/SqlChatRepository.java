package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.repository.ChatRepository;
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
public class SqlChatRepository implements ChatRepository {

    private final NamedParameterJdbcTemplate jdbc;

    @Override
    public void register(long chatId) {
        jdbc.update(
                "INSERT INTO chats (chat_id) VALUES (:chatId) ON CONFLICT DO NOTHING",
                Map.of("chatId", chatId));
    }

    @Override
    public void unregister(long chatId) {
        jdbc.update("DELETE FROM chats WHERE chat_id = :chatId", Map.of("chatId", chatId));
    }

    @Override
    public boolean isRegistered(long chatId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM chats WHERE chat_id = :chatId", Map.of("chatId", chatId), Integer.class);
        return count != null && count > 0;
    }

    @Override
    public Set<Long> findAll() {
        return new HashSet<>(jdbc.queryForList("SELECT chat_id FROM chats", Map.of(), Long.class));
    }
}
