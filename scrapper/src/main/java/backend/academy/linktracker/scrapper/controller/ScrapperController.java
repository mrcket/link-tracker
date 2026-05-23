package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.common.dto.AddLinkRequest;
import backend.academy.linktracker.common.dto.LinkResponse;
import backend.academy.linktracker.common.dto.ListLinksResponse;
import backend.academy.linktracker.common.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.exception.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.service.LinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ScrapperController {

    private static final String TG_CHAT_ID = "Tg-Chat-Id";

    private final LinkService linkService;
    private final ChatRepository chatRepository;

    @PostMapping("/tg-chat/{id}")
    public ResponseEntity<Void> registerChat(@PathVariable long id) {
        if (chatRepository.isRegistered(id)) {
            throw new ChatAlreadyExistsException(id);
        }
        chatRepository.register(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/tg-chat/{id}")
    public ResponseEntity<Void> deleteChat(@PathVariable long id) {
        if (!chatRepository.isRegistered(id)) {
            throw new ChatNotFoundException(id);
        }
        chatRepository.unregister(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/links")
    public ResponseEntity<ListLinksResponse> getLinks(
        @RequestHeader(TG_CHAT_ID) Long chatId,
        @RequestParam(required = false) String tag
    ) {
        return ResponseEntity.ok(linkService.getLinks(chatId, tag));
    }

    @PostMapping("/links")
    public ResponseEntity<LinkResponse> addLink(
        @RequestHeader(TG_CHAT_ID) Long chatId,
        @RequestBody @Valid AddLinkRequest request
    ) {
        return ResponseEntity.ok(linkService.addLink(chatId, request));
    }

    @DeleteMapping("/links")
    public ResponseEntity<LinkResponse> removeLink(
        @RequestHeader(TG_CHAT_ID) Long chatId,
        @RequestBody @Valid RemoveLinkRequest request
    ) {
        return ResponseEntity.ok(linkService.removeLink(chatId, request.getLink()));
    }
}
