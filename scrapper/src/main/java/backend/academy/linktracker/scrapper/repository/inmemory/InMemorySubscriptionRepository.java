package backend.academy.linktracker.scrapper.repository.inmemory;

import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.entity.SubscriptionKey;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemorySubscriptionRepository implements SubscriptionRepository {

    private record SubData(Set<String> tags, Set<String> filters) {}

    private final Map<SubscriptionKey, SubData> storage = new ConcurrentHashMap<>();

    @Override
    public void add(long chatId, long linkId, Set<String> tags, Set<String> filters) {
        storage.put(new SubscriptionKey(chatId, linkId), new SubData(Set.copyOf(tags), Set.copyOf(filters)));
    }

    @Override
    public void remove(long chatId, long linkId) {
        storage.remove(new SubscriptionKey(chatId, linkId));
    }

    @Override
    public boolean exists(long chatId, long linkId) {
        return storage.containsKey(new SubscriptionKey(chatId, linkId));
    }

    @Override
    public List<SubscriptionRecord> findByChatId(long chatId) {
        return storage.entrySet().stream()
                .filter(e -> e.getKey().chatId() == chatId)
                .map(e -> new SubscriptionRecord(
                        e.getKey().linkId(), e.getValue().tags(), e.getValue().filters()))
                .collect(Collectors.toList());
    }

    @Override
    public List<SubscriptionRecord> findByChatIdAndTag(long chatId, String tag) {
        return findByChatId(chatId).stream().filter(s -> s.tags().contains(tag)).collect(Collectors.toList());
    }

    @Override
    public List<Long> findChatIdsByLinkId(long linkId) {
        return storage.keySet().stream()
                .filter(k -> k.linkId() == linkId)
                .map(SubscriptionKey::chatId)
                .collect(Collectors.toList());
    }
}
