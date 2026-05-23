package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.common.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.client.LinkChecker;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkCheckerScheduler {
    private final ChatRepository chatRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final LinkRepository linkRepository;
    private final UpdateNotificationService updateNotificationService;
    private final List<LinkChecker> linkCheckers;

    @Scheduled(fixedDelayString = "${app.scrapper.check-interval-ms:60000}")
    public void checkLinks() {
        log.info("Starting link check cycle...");
        for (Long chatId : chatRepository.findAll()) {
            for (var sub : subscriptionRepository.findByChatId(chatId)) {
                linkRepository.findById(sub.linkId()).ifPresent(link ->
                    checkLink(chatId, link.getId(), link.getUrl())
                );
            }
        }
        log.info("Link check cycle complete.");
    }

    private void checkLink(long chatId, long linkId, String url) {
        LinkChecker checker = linkCheckers.stream()
            .filter(c -> c.supports(url))
            .findFirst()
            .orElse(null);

        if (checker == null) {
            log.atDebug().addKeyValue("url", url).log("No checker for url");
            return;
        }

        Optional<Instant> currentTime = checker.fetchLastUpdated(url);
        if (currentTime.isEmpty()) {
            return;
        }

        Instant fetched = currentTime.get();
        Optional<Instant> stored = linkRepository.getLastUpdatedAt(linkId);

        if (stored.isEmpty()) {
            // First check — record baseline, no notification
            linkRepository.setLastUpdatedAt(linkId, fetched);
            log.atDebug()
                .addKeyValue("url", url)
                .addKeyValue("baseline", fetched)
                .log("Recorded initial lastUpdatedAt");
            return;
        }

        if (fetched.isAfter(stored.get())) {
            linkRepository.setLastUpdatedAt(linkId, fetched);
            log.atInfo()
                .addKeyValue("url", url)
                .addKeyValue("chatId", chatId)
                .log("Update detected");
            updateNotificationService.sendUpdate(new LinkUpdate(
                linkId,
                url,
                "Обнаружено обновление",
                List.of(chatId)
            ));
        }
    }
}
