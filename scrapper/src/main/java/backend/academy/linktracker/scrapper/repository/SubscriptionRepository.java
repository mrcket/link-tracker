package backend.academy.linktracker.scrapper.repository;

import java.util.List;
import java.util.Set;

public interface SubscriptionRepository {
    void add(long chatId, long linkId, Set<String> tags, Set<String> filters);

    void remove(long chatId, long linkId);

    boolean exists(long chatId, long linkId);

    List<SubscriptionRecord> findByChatId(long chatId);

    List<SubscriptionRecord> findByChatIdAndTag(long chatId, String tag);

    List<Long> findChatIdsByLinkId(long linkId);

    record SubscriptionRecord(long linkId, Set<String> tags, Set<String> filters) {}
}
