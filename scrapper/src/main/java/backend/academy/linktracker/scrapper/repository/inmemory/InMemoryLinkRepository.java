package backend.academy.linktracker.scrapper.repository.inmemory;

import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.entity.LinkInfo;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryLinkRepository implements LinkRepository {
    private final AtomicLong idCounter = new AtomicLong(1);
    private final Map<Long, LinkInfo> byId = new ConcurrentHashMap<>();
    private final Map<String, LinkInfo> byUrl = new ConcurrentHashMap<>();
    private final Map<Long, Instant> lastUpdatedAt = new ConcurrentHashMap<>();

    @Override
    public Optional<LinkInfo> findByUrl(String url) {
        return Optional.ofNullable(byUrl.get(url));
    }

    @Override
    public Optional<LinkInfo> findById(Long id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public LinkInfo save(String url) {
        return byUrl.computeIfAbsent(url, u -> {
            LinkInfo link = new LinkInfo(idCounter.getAndIncrement(), u);
            byId.put(link.getId(), link);
            return link;
        });
    }

    @Override
    public Optional<Instant> getLastUpdatedAt(Long linkId) {
        return Optional.ofNullable(lastUpdatedAt.get(linkId));
    }

    @Override
    public void setLastUpdatedAt(Long linkId, Instant time) {
        lastUpdatedAt.put(linkId, time);
    }

    @Override
    public List<LinkInfo> findPage(int offset, int limit) {
        return new ArrayList<>(byId.values())
                .stream()
                        .sorted((a, b) -> Long.compare(a.getId(), b.getId()))
                        .skip(offset)
                        .limit(limit)
                        .toList();
    }
}
