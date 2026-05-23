package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.bot.exception.ChatNotFoundException;
import backend.academy.linktracker.bot.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.bot.exception.LinkNotFoundException;
import backend.academy.linktracker.bot.exception.ScrapperUnavailableException;
import backend.academy.linktracker.bot.properties.ScrapperProperties;
import backend.academy.linktracker.common.dto.AddLinkRequest;
import backend.academy.linktracker.common.dto.LinkResponse;
import backend.academy.linktracker.common.dto.ListLinksResponse;
import backend.academy.linktracker.common.dto.RemoveLinkRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScrapperClientRestTemplate implements ScrapperClient {

    private static final String TG_CHAT_ID_HEADER = "Tg-Chat-Id";
    private static final String LINKS_PATH = "/links";
    private static final String TG_CHAT_PATH = "/tg-chat/";

    private final RestTemplate restTemplate;
    private final ScrapperProperties scrapperProperties;

    @Override
    public void registerChat(Long chatId) {
        try {
            restTemplate.postForEntity(url(TG_CHAT_PATH + chatId), null, Void.class);
        } catch (HttpClientErrorException.Conflict e) {
            // Chat already registered — that's fine
            log.debug("Chat {} already registered", chatId);
        } catch (ResourceAccessException e) {
            throw new ScrapperUnavailableException(e.getMessage());
        }
    }

    @Override
    public void deleteChat(Long chatId) {
        try {
            restTemplate.delete(url(TG_CHAT_PATH + chatId));
        } catch (HttpClientErrorException.NotFound e) {
            throw new ChatNotFoundException(e.getMessage());
        } catch (ResourceAccessException e) {
            throw new ScrapperUnavailableException(e.getMessage());
        }
    }

    @Override
    public LinkResponse addLink(Long chatId, AddLinkRequest addLinkRequest) {
        HttpEntity<AddLinkRequest> entity = new HttpEntity<>(addLinkRequest, jsonHeaders(chatId));
        try {
            return restTemplate.postForObject(url(LINKS_PATH), entity, LinkResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ChatNotFoundException(e.getMessage());
        } catch (HttpClientErrorException.Conflict e) {
            throw new LinkAlreadyTrackedException(e.getMessage());
        } catch (ResourceAccessException e) {
            throw new ScrapperUnavailableException(e.getMessage());
        }
    }

    @Override
    public LinkResponse removeLink(Long chatId, String linkUrl) {
        HttpEntity<RemoveLinkRequest> entity = new HttpEntity<>(new RemoveLinkRequest(linkUrl), jsonHeaders(chatId));
        try {
            return restTemplate
                .exchange(url(LINKS_PATH), HttpMethod.DELETE, entity, LinkResponse.class)
                .getBody();
        } catch (HttpClientErrorException.NotFound e) {
            throw new LinkNotFoundException(e.getMessage());
        } catch (ResourceAccessException e) {
            throw new ScrapperUnavailableException(e.getMessage());
        }
    }

    @Override
    public ListLinksResponse getLinks(Long chatId, String tag) {
        String path = tag != null ? LINKS_PATH + "?tag=" + tag : LINKS_PATH;
        HttpEntity<?> entity = new HttpEntity<>(jsonHeaders(chatId));
        try {
            ListLinksResponse result = restTemplate
                .exchange(url(path), HttpMethod.GET, entity, ListLinksResponse.class)
                .getBody();
            return result != null ? result : new ListLinksResponse(List.of());
        } catch (HttpClientErrorException.NotFound e) {
            throw new ChatNotFoundException(e.getMessage());
        } catch (ResourceAccessException e) {
            throw new ScrapperUnavailableException(e.getMessage());
        }
    }

    private HttpHeaders jsonHeaders(Long chatId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(TG_CHAT_ID_HEADER, chatId.toString());
        return headers;
    }

    private String url(String path) {
        return scrapperProperties.getBaseUrl() + path;
    }
}
