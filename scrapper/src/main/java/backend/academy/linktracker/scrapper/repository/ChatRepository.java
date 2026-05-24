package backend.academy.linktracker.scrapper.repository;

import java.util.Set;

public interface ChatRepository {
    void register(long chatId);

    void unregister(long chatId);

    boolean isRegistered(long chatId);

    Set<Long> findAll();
}
