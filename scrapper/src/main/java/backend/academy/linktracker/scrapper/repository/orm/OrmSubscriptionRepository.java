package backend.academy.linktracker.scrapper.repository.orm;

import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.orm.entity.SubscriptionEntity;
import backend.academy.linktracker.scrapper.repository.orm.entity.SubscriptionId;
import backend.academy.linktracker.scrapper.repository.orm.jpa.SubscriptionJpaRepository;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "app.access-type", havingValue = "ORM")
@RequiredArgsConstructor
public class OrmSubscriptionRepository implements SubscriptionRepository {

    private final SubscriptionJpaRepository jpaRepository;

    @Override
    public void add(long chatId, long linkId, Set<String> tags, Set<String> filters) {
        jpaRepository.save(new SubscriptionEntity(chatId, linkId, tags, filters));
    }

    @Override
    public void remove(long chatId, long linkId) {
        jpaRepository.deleteById(new SubscriptionId(chatId, linkId));
    }

    @Override
    public boolean exists(long chatId, long linkId) {
        return jpaRepository.existsById(new SubscriptionId(chatId, linkId));
    }

    @Override
    public List<SubscriptionRecord> findByChatId(long chatId) {
        return jpaRepository.findById_ChatId(chatId).stream()
                .map(e -> new SubscriptionRecord(e.getId().getLinkId(), e.getTags(), e.getFilters()))
                .toList();
    }

    @Override
    public List<SubscriptionRecord> findByChatIdAndTag(long chatId, String tag) {
        return jpaRepository.findByIdChatIdAndTag(chatId, tag).stream()
                .map(e -> new SubscriptionRecord(e.getId().getLinkId(), e.getTags(), e.getFilters()))
                .toList();
    }

    @Override
    public List<Long> findChatIdsByLinkId(long linkId) {
        return jpaRepository.findById_LinkId(linkId).stream()
                .map(e -> e.getId().getChatId())
                .collect(Collectors.toList());
    }
}
