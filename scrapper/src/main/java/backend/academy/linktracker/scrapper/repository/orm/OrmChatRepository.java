package backend.academy.linktracker.scrapper.repository.orm;

import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.orm.entity.ChatEntity;
import backend.academy.linktracker.scrapper.repository.orm.jpa.ChatJpaRepository;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "app.access-type", havingValue = "ORM")
@RequiredArgsConstructor
public class OrmChatRepository implements ChatRepository {

    private final ChatJpaRepository jpaRepository;

    @Override
    public void register(long chatId) {
        if (!jpaRepository.existsById(chatId)) {
            jpaRepository.save(new ChatEntity(chatId));
        }
    }

    @Override
    public void unregister(long chatId) {
        jpaRepository.deleteById(chatId);
    }

    @Override
    public boolean isRegistered(long chatId) {
        return jpaRepository.existsById(chatId);
    }

    @Override
    public Set<Long> findAll() {
        return jpaRepository.findAll().stream().map(ChatEntity::getChatId).collect(Collectors.toSet());
    }
}
