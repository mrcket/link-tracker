package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.entity.LinkInfo;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "app.access-type", havingValue = "SQL", matchIfMissing = true)
@RequiredArgsConstructor
public class SqlLinkRepository implements LinkRepository {

    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<LinkInfo> LINK_MAPPER =
            (rs, rowNum) -> new LinkInfo(rs.getLong("id"), rs.getString("url"));

    @Override
    public Optional<LinkInfo> findByUrl(String url) {
        List<LinkInfo> results =
                jdbc.query("SELECT id, url FROM links WHERE url = :url", Map.of("url", url), LINK_MAPPER);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.getFirst());
    }

    @Override
    public Optional<LinkInfo> findById(Long id) {
        List<LinkInfo> results =
                jdbc.query("SELECT id, url FROM links WHERE id = :id", Map.of("id", id), LINK_MAPPER);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.getFirst());
    }

    @Override
    public LinkInfo save(String url) {
        jdbc.update(
                "INSERT INTO links (url) VALUES (:url) ON CONFLICT (url) DO NOTHING", Map.of("url", url));
        return findByUrl(url).orElseThrow();
    }

    @Override
    public Optional<Instant> getLastUpdatedAt(Long linkId) {
        List<Instant> results = jdbc.query(
                "SELECT last_updated_at FROM links WHERE id = :id",
                Map.of("id", linkId),
                (rs, rowNum) -> {
                    Timestamp ts = rs.getTimestamp("last_updated_at");
                    return ts != null ? ts.toInstant() : null;
                });
        return results.isEmpty() ? Optional.empty() : Optional.ofNullable(results.getFirst());
    }

    @Override
    public void setLastUpdatedAt(Long linkId, Instant time) {
        jdbc.update(
                "UPDATE links SET last_updated_at = :time WHERE id = :id",
                Map.of("id", linkId, "time", Timestamp.from(time)));
    }

    @Override
    public List<LinkInfo> findPage(int offset, int limit) {
        return jdbc.query(
                "SELECT id, url FROM links ORDER BY id LIMIT :limit OFFSET :offset",
                Map.of("limit", limit, "offset", offset),
                LINK_MAPPER);
    }
}
