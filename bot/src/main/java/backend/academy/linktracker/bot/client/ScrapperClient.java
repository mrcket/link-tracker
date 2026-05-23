package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.common.dto.AddLinkRequest;
import backend.academy.linktracker.common.dto.LinkResponse;
import backend.academy.linktracker.common.dto.ListLinksResponse;
import java.util.List;

public interface ScrapperClient {
    void registerChat(Long chatId);
    void deleteChat(Long chatId);

    LinkResponse  addLink(Long chatId, AddLinkRequest addLinkRequest);
    LinkResponse  removeLink(Long chatId, String url);
    ListLinksResponse getLinks(Long chatId, String tag);

}
