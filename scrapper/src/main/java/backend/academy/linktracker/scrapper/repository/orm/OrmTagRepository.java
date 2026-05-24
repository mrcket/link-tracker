package backend.academy.linktracker.scrapper.repository.orm;

import backend.academy.linktracker.scrapper.repository.TagRepository;
import backend.academy.linktracker.scrapper.repository.orm.entity.SubscriptionEntity;
import backend.academy.linktracker.scrapper.repository.orm.entity.SubscriptionId;
import backend.academy.linktracker.scrapper.repository.orm.jpa.SubscriptionJpaRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@ConditionalOnProperty(name = "app.access-type", havingValue = "ORM")
@RequiredArgsConstructor
public class OrmTagRepository implements TagRepository {

    private final SubscriptionJpaRepository jpaRepository;

    @Override
    public Set<String> findBySubscription(long chatId, long linkId) {
        return jpaRepository
                .findById(new SubscriptionId(chatId, linkId))
                .map(SubscriptionEntity::getTags)
                .orElse(Set.of());
    }

    @Override
    @Transactional
    public void add(long chatId, long linkId, String tag) {
        jpaRepository.findById(new SubscriptionId(chatId, linkId)).ifPresent(entity -> {
            entity.getTags().add(tag);
            jpaRepository.save(entity);
        });
    }

    @Override
    @Transactional
    public void remove(long chatId, long linkId, String tag) {
        jpaRepository.findById(new SubscriptionId(chatId, linkId)).ifPresent(entity -> {
            entity.getTags().remove(tag);
            jpaRepository.save(entity);
        });
    }

    @Override
    @Transactional
    public void removeAll(long chatId, long linkId) {
        jpaRepository.findById(new SubscriptionId(chatId, linkId)).ifPresent(entity -> {
            entity.getTags().clear();
            jpaRepository.save(entity);
        });
    }
}
