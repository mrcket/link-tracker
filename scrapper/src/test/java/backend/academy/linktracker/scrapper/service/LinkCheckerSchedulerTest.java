package backend.academy.linktracker.scrapper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.common.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.client.LinkChecker;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository.SubscriptionRecord;
import backend.academy.linktracker.scrapper.repository.entity.LinkInfo;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkCheckerSchedulerTest {

    @Mock
    private ChatRepository chatRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private LinkRepository linkRepository;

    @Mock
    private UpdateNotificationService updateNotificationService;

    @Mock
    private LinkChecker linkChecker;

    private LinkCheckerScheduler scheduler;

    @BeforeEach
    void setUp() {
        scheduler = new LinkCheckerScheduler(
                chatRepository,
                subscriptionRepository,
                linkRepository,
                updateNotificationService,
                List.of(linkChecker));
    }

    @Test
    void checkLinks_updateDetected_sendsNotificationAndUpdatesTimestamp() {
        long chatId = 1L;
        long linkId = 10L;
        String url = "https://github.com/user/repo";
        Instant baseline = Instant.parse("2024-01-01T00:00:00Z");
        Instant newer = Instant.parse("2024-01-02T00:00:00Z");

        when(chatRepository.findAll()).thenReturn(Set.of(chatId));
        when(subscriptionRepository.findByChatId(chatId))
                .thenReturn(List.of(new SubscriptionRecord(linkId, Set.of(), Set.of())));
        when(linkRepository.findById(linkId)).thenReturn(Optional.of(new LinkInfo(linkId, url)));
        when(linkChecker.supports(url)).thenReturn(true);
        when(linkChecker.fetchLastUpdated(url)).thenReturn(Optional.of(newer));
        when(linkRepository.getLastUpdatedAt(linkId)).thenReturn(Optional.of(baseline));

        scheduler.checkLinks();

        verify(linkRepository).setLastUpdatedAt(linkId, newer);
        ArgumentCaptor<LinkUpdate> captor = ArgumentCaptor.forClass(LinkUpdate.class);
        verify(updateNotificationService).sendUpdate(captor.capture());
        assertThat(captor.getValue().getUrl()).isEqualTo(url);
        assertThat(captor.getValue().getTgChatIds()).containsExactly(chatId);
    }

    @Test
    void checkLinks_firstCheck_recordsBaselineWithoutNotification() {
        long chatId = 2L;
        long linkId = 20L;
        String url = "https://github.com/user/repo2";
        Instant fetched = Instant.parse("2024-03-01T00:00:00Z");

        when(chatRepository.findAll()).thenReturn(Set.of(chatId));
        when(subscriptionRepository.findByChatId(chatId))
                .thenReturn(List.of(new SubscriptionRecord(linkId, Set.of(), Set.of())));
        when(linkRepository.findById(linkId)).thenReturn(Optional.of(new LinkInfo(linkId, url)));
        when(linkChecker.supports(url)).thenReturn(true);
        when(linkChecker.fetchLastUpdated(url)).thenReturn(Optional.of(fetched));
        when(linkRepository.getLastUpdatedAt(linkId)).thenReturn(Optional.empty());

        scheduler.checkLinks();

        verify(linkRepository).setLastUpdatedAt(linkId, fetched);
        verify(updateNotificationService, never()).sendUpdate(any());
    }

    @Test
    void checkLinks_noUpdateDetected_noNotification() {
        long chatId = 3L;
        long linkId = 30L;
        String url = "https://github.com/user/repo3";
        Instant same = Instant.parse("2024-05-01T00:00:00Z");

        when(chatRepository.findAll()).thenReturn(Set.of(chatId));
        when(subscriptionRepository.findByChatId(chatId))
                .thenReturn(List.of(new SubscriptionRecord(linkId, Set.of(), Set.of())));
        when(linkRepository.findById(linkId)).thenReturn(Optional.of(new LinkInfo(linkId, url)));
        when(linkChecker.supports(url)).thenReturn(true);
        when(linkChecker.fetchLastUpdated(url)).thenReturn(Optional.of(same));
        when(linkRepository.getLastUpdatedAt(linkId)).thenReturn(Optional.of(same));

        scheduler.checkLinks();

        verify(updateNotificationService, never()).sendUpdate(any());
    }

    @Test
    void checkLinks_noCheckerForUrl_skipsLinkCompletely() {
        long chatId = 4L;
        long linkId = 40L;
        String url = "https://unknown-site.com/page";

        when(chatRepository.findAll()).thenReturn(Set.of(chatId));
        when(subscriptionRepository.findByChatId(chatId))
                .thenReturn(List.of(new SubscriptionRecord(linkId, Set.of(), Set.of())));
        when(linkRepository.findById(linkId)).thenReturn(Optional.of(new LinkInfo(linkId, url)));
        when(linkChecker.supports(url)).thenReturn(false);

        scheduler.checkLinks();

        verify(linkRepository, never()).getLastUpdatedAt(any());
        verify(updateNotificationService, never()).sendUpdate(any());
    }

    @Test
    void checkLinks_checkerReturnsEmpty_noNotification() {
        long chatId = 5L;
        long linkId = 50L;
        String url = "https://github.com/user/repo5";

        when(chatRepository.findAll()).thenReturn(Set.of(chatId));
        when(subscriptionRepository.findByChatId(chatId))
                .thenReturn(List.of(new SubscriptionRecord(linkId, Set.of(), Set.of())));
        when(linkRepository.findById(linkId)).thenReturn(Optional.of(new LinkInfo(linkId, url)));
        when(linkChecker.supports(url)).thenReturn(true);
        when(linkChecker.fetchLastUpdated(url)).thenReturn(Optional.empty());

        scheduler.checkLinks();

        verify(updateNotificationService, never()).sendUpdate(any());
    }
}
