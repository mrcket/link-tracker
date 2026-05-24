package backend.academy.linktracker.scrapper.repository.inmemory;

import backend.academy.linktracker.scrapper.repository.ChatRepository;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryChatRepository implements ChatRepository {
    private final Set<Long> chats = ConcurrentHashMap.newKeySet();

    @Override
    public void register(long chatId) {
        chats.add(chatId);
    }

    @Override
    public void unregister(long chatId) {
        chats.remove(chatId);
    }

    @Override
    public boolean isRegistered(long chatId) {
        return chats.contains(chatId);
    }

    @Override
    public Set<Long> findAll() {
        return Set.copyOf(chats);
    }
}
