package backend.academy.linktracker.scrapper.repository.orm.jpa;

import backend.academy.linktracker.scrapper.repository.orm.entity.SubscriptionEntity;
import backend.academy.linktracker.scrapper.repository.orm.entity.SubscriptionId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubscriptionJpaRepository extends JpaRepository<SubscriptionEntity, SubscriptionId> {

    List<SubscriptionEntity> findById_ChatId(Long chatId);

    List<SubscriptionEntity> findById_LinkId(Long linkId);

    @Query("SELECT s FROM SubscriptionEntity s JOIN s.tags t WHERE s.id.chatId = :chatId AND t = :tag")
    List<SubscriptionEntity> findByIdChatIdAndTag(@Param("chatId") Long chatId, @Param("tag") String tag);
}
