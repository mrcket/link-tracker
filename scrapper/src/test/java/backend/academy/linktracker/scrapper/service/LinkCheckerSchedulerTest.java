package backend.academy.linktracker.scrapper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.common.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.client.LinkChecker;
import backend.academy.linktracker.scrapper.client.LinkUpdateDetails;
import backend.academy.linktracker.scrapper.properties.ScrapperProperties;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.entity.LinkInfo;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkCheckerSchedulerTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private LinkRepository linkRepository;

    @Mock
    private NotificationSender notificationSender;

    @Mock
    private LinkChecker linkChecker;

    private LinkCheckerScheduler scheduler;

    @BeforeEach
    void setUp() {
        ScrapperProperties props = new ScrapperProperties();
        props.setBatchSize(100);
        props.setThreads(1);
        props.setCheckIntervalMs(60000);
        scheduler = new LinkCheckerScheduler(
                linkRepository, subscriptionRepository, notificationSender, List.of(linkChecker), props);
    }

    @Test
    void checkLinks_updateDetected_sendsNotificationAndUpdatesTimestamp() {
        long chatId = 1L;
        long linkId = 10L;
        String url = "https://github.com/user/repo";
        Instant baseline = Instant.parse("2024-01-01T00:00:00Z");
        Instant newer = Instant.parse("2024-01-02T00:00:00Z");

        when(linkRepository.findPage(0, 100)).thenReturn(List.of(new LinkInfo(linkId, url)));
        when(linkChecker.supports(url)).thenReturn(true);
        when(linkChecker.fetchUpdate(url)).thenReturn(Optional.of(new LinkUpdateDetails(newer, "Update message")));
        when(linkRepository.getLastUpdatedAt(linkId)).thenReturn(Optional.of(baseline));
        when(subscriptionRepository.findChatIdsByLinkId(linkId)).thenReturn(List.of(chatId));

        scheduler.checkLinks();

        verify(linkRepository).setLastUpdatedAt(linkId, newer);
        ArgumentCaptor<LinkUpdate> captor = ArgumentCaptor.forClass(LinkUpdate.class);
        verify(notificationSender).sendUpdate(captor.capture());
        assertThat(captor.getValue().getUrl()).isEqualTo(url);
        assertThat(captor.getValue().getTgChatIds()).containsExactly(chatId);
        assertThat(captor.getValue().getDescription()).isEqualTo("Update message");
    }

    @Test
    void checkLinks_firstCheck_recordsBaselineWithoutNotification() {
        long linkId = 20L;
        String url = "https://github.com/user/repo2";
        Instant fetched = Instant.parse("2024-03-01T00:00:00Z");

        when(linkRepository.findPage(0, 100)).thenReturn(List.of(new LinkInfo(linkId, url)));

        when(linkChecker.supports(url)).thenReturn(true);
        when(linkChecker.fetchUpdate(url)).thenReturn(Optional.of(new LinkUpdateDetails(fetched, "First")));
        when(linkRepository.getLastUpdatedAt(linkId)).thenReturn(Optional.empty());

        scheduler.checkLinks();

        verify(linkRepository).setLastUpdatedAt(linkId, fetched);
        verify(notificationSender, never()).sendUpdate(any());
    }

    @Test
    void checkLinks_noUpdateDetected_noNotification() {
        long linkId = 30L;
        String url = "https://github.com/user/repo3";
        Instant same = Instant.parse("2024-05-01T00:00:00Z");

        when(linkRepository.findPage(0, 100)).thenReturn(List.of(new LinkInfo(linkId, url)));

        when(linkChecker.supports(url)).thenReturn(true);
        when(linkChecker.fetchUpdate(url)).thenReturn(Optional.of(new LinkUpdateDetails(same, "msg")));
        when(linkRepository.getLastUpdatedAt(linkId)).thenReturn(Optional.of(same));

        scheduler.checkLinks();

        verify(notificationSender, never()).sendUpdate(any());
    }

    @Test
    void checkLinks_noCheckerForUrl_skipsLink() {
        long linkId = 40L;
        String url = "https://unknown-site.com/page";

        when(linkRepository.findPage(0, 100)).thenReturn(List.of(new LinkInfo(linkId, url)));

        when(linkChecker.supports(url)).thenReturn(false);

        scheduler.checkLinks();

        verify(linkRepository, never()).getLastUpdatedAt(any());
        verify(notificationSender, never()).sendUpdate(any());
    }

    @Test
    void checkLinks_checkerReturnsEmpty_noNotification() {
        long linkId = 50L;
        String url = "https://github.com/user/repo5";

        when(linkRepository.findPage(0, 100)).thenReturn(List.of(new LinkInfo(linkId, url)));

        when(linkChecker.supports(url)).thenReturn(true);
        when(linkChecker.fetchUpdate(url)).thenReturn(Optional.empty());

        scheduler.checkLinks();

        verify(notificationSender, never()).sendUpdate(any());
    }

    @Test
    void checkLinks_linkThrowsException_otherLinksStillProcessed() {
        long linkId1 = 60L;
        long linkId2 = 61L;
        String url1 = "https://github.com/user/repo6";
        String url2 = "https://github.com/user/repo7";
        Instant t = Instant.parse("2024-06-01T00:00:00Z");

        when(linkRepository.findPage(0, 100))
                .thenReturn(List.of(new LinkInfo(linkId1, url1), new LinkInfo(linkId2, url2)));

        when(linkChecker.supports(url1)).thenReturn(true);
        when(linkChecker.supports(url2)).thenReturn(true);
        when(linkChecker.fetchUpdate(url1)).thenThrow(new RuntimeException("API error"));
        when(linkChecker.fetchUpdate(url2)).thenReturn(Optional.of(new LinkUpdateDetails(t, "ok")));
        when(linkRepository.getLastUpdatedAt(linkId2)).thenReturn(Optional.empty());

        scheduler.checkLinks();

        verify(linkRepository).setLastUpdatedAt(linkId2, t);
        verify(notificationSender, never()).sendUpdate(any());
    }
}
