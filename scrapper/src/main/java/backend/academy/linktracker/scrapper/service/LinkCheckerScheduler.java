package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.common.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.client.LinkChecker;
import backend.academy.linktracker.scrapper.client.LinkUpdateDetails;
import backend.academy.linktracker.scrapper.properties.ScrapperProperties;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.entity.LinkInfo;
import jakarta.annotation.PreDestroy;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LinkCheckerScheduler {

    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final NotificationSender notificationSender;
    private final List<LinkChecker> linkCheckers;
    private final int batchSize;
    private final ExecutorService executor;

    public LinkCheckerScheduler(
            LinkRepository linkRepository,
            SubscriptionRepository subscriptionRepository,
            NotificationSender notificationSender,
            List<LinkChecker> linkCheckers,
            ScrapperProperties properties) {
        this.linkRepository = linkRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.notificationSender = notificationSender;
        this.linkCheckers = linkCheckers;
        this.batchSize = Math.max(50, Math.min(500, properties.getBatchSize()));
        int threads = Math.max(1, properties.getThreads());
        this.executor = Executors.newFixedThreadPool(threads);
    }

    @PreDestroy
    void destroy() {
        executor.shutdownNow();
    }

    @Scheduled(fixedDelayString = "${app.scrapper.check-interval-ms:60000}")
    public void checkLinks() {
        log.info("Starting link check cycle (batchSize={})...", batchSize);
        List<String> failedUrls = new ArrayList<>();
        int offset = 0;
        List<LinkInfo> batch;

        do {
            batch = linkRepository.findPage(offset, batchSize);
            List<String> batchFailed = processBatch(batch);
            failedUrls.addAll(batchFailed);
            offset += batchSize;
        } while (batch.size() == batchSize);

        if (!failedUrls.isEmpty()) {
            log.warn("Failed to process {} link(s): {}", failedUrls.size(), failedUrls);
        }
        log.info("Link check cycle complete.");
    }

    private List<String> processBatch(List<LinkInfo> batch) {
        List<CompletableFuture<String>> futures = batch.stream()
                .map(link -> CompletableFuture.supplyAsync(() -> checkLinkSafe(link), executor))
                .toList();

        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();

        return futures.stream()
                .map(f -> f.getNow(null))
                .filter(url -> url != null)
                .toList();
    }

    private String checkLinkSafe(LinkInfo link) {
        try {
            checkLink(link.getId(), link.getUrl());
            return null;
        } catch (Exception e) {
            log.atError().addKeyValue("url", link.getUrl()).setCause(e).log("Failed to process link");
            return link.getUrl();
        }
    }

    private void checkLink(long linkId, String url) {
        LinkChecker checker =
                linkCheckers.stream().filter(c -> c.supports(url)).findFirst().orElse(null);

        if (checker == null) {
            log.atDebug().addKeyValue("url", url).log("No checker for url");
            return;
        }

        Optional<LinkUpdateDetails> details = checker.fetchUpdate(url);
        if (details.isEmpty()) {
            return;
        }

        Instant fetched = details.orElseThrow().updatedAt();
        Optional<Instant> stored = linkRepository.getLastUpdatedAt(linkId);

        if (stored.isEmpty()) {
            linkRepository.setLastUpdatedAt(linkId, fetched);
            log.atDebug()
                    .addKeyValue("url", url)
                    .addKeyValue("baseline", fetched)
                    .log("Recorded initial lastUpdatedAt");
            return;
        }

        if (fetched.isAfter(stored.orElseThrow())) {
            linkRepository.setLastUpdatedAt(linkId, fetched);
            List<Long> chatIds = subscriptionRepository.findChatIdsByLinkId(linkId);
            if (!chatIds.isEmpty()) {
                log.atInfo()
                        .addKeyValue("url", url)
                        .addKeyValue("chats", chatIds)
                        .log("Update detected");
                notificationSender.sendUpdate(
                        new LinkUpdate(linkId, url, details.orElseThrow().description(), chatIds));
            }
        }
    }
}
