package backend.academy.linktracker.bot.handler;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.exception.ChatNotFoundException;
import backend.academy.linktracker.bot.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.bot.state.StateManager;
import backend.academy.linktracker.bot.state.TrackDialogData;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.common.dto.AddLinkRequest;
import backend.academy.linktracker.common.util.UrlNormalizer;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class TrackCommandHandler extends AbstractCommandHandler {
    private static final String COMMAND = "/track";
    private static final String DESCRIPTION = "начать отслеживание новой ссылки";

    private final StateManager stateManager;
    private final ScrapperClient scrapperClient;
    private final UrlNormalizer urlNormalizer;

    public TrackCommandHandler(StateManager stateManager, ScrapperClient scrapperClient, UrlNormalizer urlNormalizer) {
        super(COMMAND, DESCRIPTION);
        this.stateManager = stateManager;
        this.scrapperClient = scrapperClient;
        this.urlNormalizer = urlNormalizer;
    }

    @Override
    public boolean supports(String command) {
        return COMMAND.equalsIgnoreCase(command);
    }

    @Override
    public String handle(Long chatId, String args) {
        stateManager.setState(chatId, UserState.AWAITING_URL);
        stateManager.getData(chatId);
        return "Введите ссылку для отслеживания (или /cancel для отмены):";
    }

    public String continueDialog(Long chatId, String text) {
        UserState state = stateManager.getState(chatId);
        TrackDialogData data = stateManager.getData(chatId);

        if (state == UserState.AWAITING_URL) {
            return handleUrlInput(chatId, text, data);
        } else if (state == UserState.AWAITING_TAGS) {
            return handleTagsInput(chatId, text, data);
        } else {
            stateManager.clear(chatId);
            return "Произошла ошибка. Попробуйте снова /track";
        }
    }

    private String handleUrlInput(Long chatId, String url, TrackDialogData data) {
        if (!urlNormalizer.isValidURL(url)) {
            return "Некорректный URL. Убедитесь, что ссылка начинается с http:// или https://\n"
                    + "Попробуйте снова или /cancel";
        }

        String normalized = urlNormalizer.normalizedURL(url);
        data.setUrl(normalized);
        stateManager.setState(chatId, UserState.AWAITING_TAGS);
        return "Ссылка принята: " + normalized + "\n"
                + "Введите теги через запятую (например: работа, бот, java) или напишите /skip чтобы пропустить:";
    }

    private String handleTagsInput(Long chatId, String input, TrackDialogData data) {
        Set<String> tags = Set.of();
        if (!"/skip".equalsIgnoreCase(input.trim())) {
            tags = Arrays.stream(input.split(","))
                    .map(String::trim)
                    .filter(tag -> !tag.isEmpty())
                    .collect(Collectors.toSet());
        }

        data.addTags(tags);

        try {
            AddLinkRequest request = new AddLinkRequest(data.getUrl(), data.getTags(), data.getFilters());
            scrapperClient.addLink(chatId, request);

            String response = "✅ Ссылка успешно добавлена в отслеживание!\n" + "🔗 " + data.getUrl();
            if (!data.getTags().isEmpty()) {
                response += "\n🏷️ Теги: " + String.join(", ", data.getTags());
            }
            return response;
        } catch (LinkAlreadyTrackedException e) {
            return "⚠️ Ссылка уже отслеживается.";
        } catch (ChatNotFoundException e) {
            return "❌ Ваш чат не зарегистрирован. Используйте /start.";
        } catch (Exception e) {
            return "❌ Ошибка при добавлении ссылки: " + e.getMessage();
        } finally {
            stateManager.clear(chatId);
        }
    }
}
