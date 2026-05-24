package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.repository.entity.LinkInfo;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface LinkRepository {
    Optional<LinkInfo> findByUrl(String url);

    Optional<LinkInfo> findById(Long id);

    LinkInfo save(String url);

    Optional<Instant> getLastUpdatedAt(Long linkId);

    void setLastUpdatedAt(Long linkId, Instant time);

    List<LinkInfo> findPage(int offset, int limit);
}
