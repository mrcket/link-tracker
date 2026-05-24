package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.common.dto.AddLinkRequest;
import backend.academy.linktracker.common.dto.LinkResponse;
import backend.academy.linktracker.common.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.entity.LinkInfo;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LinkService {
    private final ChatRepository chatRepository;
    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;

    @Transactional
    public LinkResponse addLink(long chatId, AddLinkRequest request) {
        if (!chatRepository.isRegistered(chatId)) {
            throw new ChatNotFoundException(chatId);
        }

        LinkInfo link = linkRepository.save(request.getLink());

        if (subscriptionRepository.exists(chatId, link.getId())) {
            throw new LinkAlreadyTrackedException(request.getLink());
        }

        Set<String> tags = request.getTags() != null ? request.getTags() : Set.of();
        Set<String> filters = request.getFilters() != null ? request.getFilters() : Set.of();
        subscriptionRepository.add(chatId, link.getId(), tags, filters);

        return new LinkResponse(link.getId(), link.getUrl(), tags, filters);
    }

    @Transactional
    public LinkResponse removeLink(long chatId, String url) {
        LinkInfo link = linkRepository.findByUrl(url).orElseThrow(() -> new LinkNotFoundException(url));

        if (!subscriptionRepository.exists(chatId, link.getId())) {
            throw new LinkNotFoundException(url);
        }

        subscriptionRepository.remove(chatId, link.getId());
        return new LinkResponse(link.getId(), link.getUrl(), Set.of(), Set.of());
    }

    public ListLinksResponse getLinks(long chatId, String tag) {
        if (!chatRepository.isRegistered(chatId)) {
            throw new ChatNotFoundException(chatId);
        }

        List<SubscriptionRepository.SubscriptionRecord> subs = tag != null
                ? subscriptionRepository.findByChatIdAndTag(chatId, tag)
                : subscriptionRepository.findByChatId(chatId);

        List<LinkResponse> responses = subs.stream()
                .map(sub -> {
                    LinkInfo link = linkRepository.findById(sub.linkId()).orElseThrow();
                    return new LinkResponse(link.getId(), link.getUrl(), sub.tags(), sub.filters());
                })
                .collect(Collectors.toList());

        return new ListLinksResponse(responses);
    }
}
