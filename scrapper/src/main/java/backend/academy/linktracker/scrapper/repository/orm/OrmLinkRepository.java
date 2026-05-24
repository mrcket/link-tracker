package backend.academy.linktracker.scrapper.repository.orm;

import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.entity.LinkInfo;
import backend.academy.linktracker.scrapper.repository.orm.entity.LinkEntity;
import backend.academy.linktracker.scrapper.repository.orm.jpa.LinkJpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "app.access-type", havingValue = "ORM")
@RequiredArgsConstructor
public class OrmLinkRepository implements LinkRepository {

    private final LinkJpaRepository jpaRepository;

    @Override
    public Optional<LinkInfo> findByUrl(String url) {
        return jpaRepository.findByUrl(url).map(e -> new LinkInfo(e.getId(), e.getUrl()));
    }

    @Override
    public Optional<LinkInfo> findById(Long id) {
        return jpaRepository.findById(id).map(e -> new LinkInfo(e.getId(), e.getUrl()));
    }

    @Override
    public LinkInfo save(String url) {
        return jpaRepository
                .findByUrl(url)
                .map(e -> new LinkInfo(e.getId(), e.getUrl()))
                .orElseGet(() -> {
                    LinkEntity entity = new LinkEntity();
                    entity.setUrl(url);
                    LinkEntity saved = jpaRepository.save(entity);
                    return new LinkInfo(saved.getId(), saved.getUrl());
                });
    }

    @Override
    public Optional<Instant> getLastUpdatedAt(Long linkId) {
        return jpaRepository.findById(linkId).map(LinkEntity::getLastUpdatedAt);
    }

    @Override
    public void setLastUpdatedAt(Long linkId, Instant time) {
        jpaRepository.findById(linkId).ifPresent(entity -> {
            entity.setLastUpdatedAt(time);
            jpaRepository.save(entity);
        });
    }

    @Override
    public List<LinkInfo> findPage(int offset, int limit) {
        int page = offset / limit;
        return jpaRepository.findAll(PageRequest.of(page, limit)).stream()
                .map(e -> new LinkInfo(e.getId(), e.getUrl()))
                .toList();
    }
}
