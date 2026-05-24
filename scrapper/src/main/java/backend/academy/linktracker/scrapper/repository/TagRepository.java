package backend.academy.linktracker.scrapper.repository;

import java.util.Set;

public interface TagRepository {
    Set<String> findBySubscription(long chatId, long linkId);

    void add(long chatId, long linkId, String tag);

    void remove(long chatId, long linkId, String tag);

    void removeAll(long chatId, long linkId);
}
