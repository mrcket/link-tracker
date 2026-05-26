package backend.academy.linktracker.scrapper.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import backend.academy.linktracker.scrapper.client.GitHubApiClient;
import backend.academy.linktracker.scrapper.client.StackOverflowApiClient;
import backend.academy.linktracker.scrapper.repository.entity.LinkInfo;
import backend.academy.linktracker.scrapper.service.LinkCheckerScheduler;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@Transactional
@Rollback
class RepositoryIntegrationTest {

    @MockitoBean
    private LinkCheckerScheduler linkCheckerScheduler;

    @MockitoBean
    private GitHubApiClient gitHubApiClient;

    @MockitoBean
    private StackOverflowApiClient stackOverflowApiClient;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private TagRepository tagRepository;

    @Test
    void addLink_savedInDatabase() {
        chatRepository.register(200L);
        LinkInfo link = linkRepository.save("https://github.com/test/add-link");

        assertThat(link).isNotNull();
        assertThat(link.getUrl()).isEqualTo("https://github.com/test/add-link");

        assertThat(linkRepository.findByUrl("https://github.com/test/add-link")).isPresent();
        assertThat(linkRepository.findById(link.getId())).isPresent();
    }

    @Test
    void removeLink_notPresentAfterDeletion() {
        chatRepository.register(201L);
        LinkInfo link = linkRepository.save("https://github.com/test/remove-link");
        subscriptionRepository.add(201L, link.getId(), Set.of(), Set.of());

        assertThat(subscriptionRepository.exists(201L, link.getId())).isTrue();
        subscriptionRepository.remove(201L, link.getId());
        assertThat(subscriptionRepository.exists(201L, link.getId())).isFalse();
    }

    @Test
    void addDuplicateSubscription_throwsException() {
        chatRepository.register(202L);
        LinkInfo link = linkRepository.save("https://github.com/test/duplicate");
        subscriptionRepository.add(202L, link.getId(), Set.of(), Set.of());

        assertThatThrownBy(() -> subscriptionRepository.add(202L, link.getId(), Set.of(), Set.of()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void saveSameUrlTwice_returnsExistingLink() {
        LinkInfo first = linkRepository.save("https://github.com/test/same-url");
        LinkInfo second = linkRepository.save("https://github.com/test/same-url");

        assertThat(first.getId()).isEqualTo(second.getId());
    }

    @Test
    void findByChatIdAndTag_returnsOnlyMatchingSubscriptions() {
        chatRepository.register(203L);
        LinkInfo link1 = linkRepository.save("https://github.com/test/tag-link1");
        LinkInfo link2 = linkRepository.save("https://github.com/test/tag-link2");
        subscriptionRepository.add(203L, link1.getId(), Set.of("java"), Set.of());
        subscriptionRepository.add(203L, link2.getId(), Set.of("python"), Set.of());

        var javaLinks = subscriptionRepository.findByChatIdAndTag(203L, "java");
        assertThat(javaLinks).hasSize(1);
        assertThat(javaLinks.getFirst().linkId()).isEqualTo(link1.getId());
    }

    @Test
    void tagRepository_crudOperations() {
        chatRepository.register(204L);
        LinkInfo link = linkRepository.save("https://github.com/test/tag-crud");
        subscriptionRepository.add(204L, link.getId(), Set.of("initial"), Set.of());

        tagRepository.add(204L, link.getId(), "added");
        Set<String> tags = tagRepository.findBySubscription(204L, link.getId());
        assertThat(tags).contains("initial", "added");

        tagRepository.remove(204L, link.getId(), "initial");
        assertThat(tagRepository.findBySubscription(204L, link.getId())).containsOnly("added");

        tagRepository.removeAll(204L, link.getId());
        assertThat(tagRepository.findBySubscription(204L, link.getId())).isEmpty();
    }

    @Test
    void migrationsApplied_applicationStartsSuccessfully() {
        assertThat(chatRepository).isNotNull();
        assertThat(linkRepository).isNotNull();
        assertThat(subscriptionRepository).isNotNull();
    }

    @Test
    void findPage_returnsLinksInBatches() {
        for (int i = 0; i < 5; i++) {
            linkRepository.save("https://github.com/test/page-link-" + i);
        }

        var page1 = linkRepository.findPage(0, 3);
        var page2 = linkRepository.findPage(3, 3);

        assertThat(page1).hasSize(3);
        assertThat(page2.size()).isLessThanOrEqualTo(3);
    }

    @Test
    void findChatIdsByLinkId_returnsAllSubscribedChats() {
        chatRepository.register(210L);
        chatRepository.register(211L);
        LinkInfo link = linkRepository.save("https://github.com/test/multi-sub");
        subscriptionRepository.add(210L, link.getId(), Set.of(), Set.of());
        subscriptionRepository.add(211L, link.getId(), Set.of(), Set.of());

        var chatIds = subscriptionRepository.findChatIdsByLinkId(link.getId());

        assertThat(chatIds).containsExactlyInAnyOrder(210L, 211L);
    }

    @Test
    void findChatIdsByLinkId_noSubscriptions_returnsEmpty() {
        LinkInfo link = linkRepository.save("https://github.com/test/no-subs");

        var chatIds = subscriptionRepository.findChatIdsByLinkId(link.getId());

        assertThat(chatIds).isEmpty();
    }
}
