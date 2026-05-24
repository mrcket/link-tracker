package backend.academy.linktracker.bot.handler;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.exception.ChatNotFoundException;
import backend.academy.linktracker.bot.exception.LinkNotFoundException;
import backend.academy.linktracker.bot.exception.ScrapperUnavailableException;
import backend.academy.linktracker.common.util.UrlNormalizer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UntrackCommandHandler extends AbstractCommandHandler {
    private static final String COMMAND = "/untrack";
    private static final String DESCRIPTION = "остановить отслеживание ссылки";

    private final ScrapperClient scrapperClient;
    private final UrlNormalizer urlNormalizer;

    public UntrackCommandHandler(ScrapperClient scrapperClient, UrlNormalizer urlNormalizer) {
        super(COMMAND, DESCRIPTION);
        this.scrapperClient = scrapperClient;
        this.urlNormalizer = urlNormalizer;
    }

    @Override
    public boolean supports(String command) {
        return COMMAND.equalsIgnoreCase(command);
    }

    @Override
    public String handle(Long chatId, String args) {
        if (args == null || args.isBlank()) {
            return "❌ Укажите ссылку, которую нужно перестать отслеживать.\n"
                    + "Пример: /untrack https://github.com/user/repo";
        }

        String url = args.trim();

        if (!urlNormalizer.isValidURL(url)) {
            return "❌ Некорректный URL. Убедитесь, что ссылка начинается с http:// или https://.";
        }

        String normalizedUrl = urlNormalizer.normalizedURL(url);

        try {
            scrapperClient.removeLink(chatId, normalizedUrl);
            log.atInfo()
                    .addKeyValue("chatId", chatId)
                    .addKeyValue("url", normalizedUrl)
                    .log("Link removed");
            return "✅ Ссылка больше не отслеживается: " + normalizedUrl;
        } catch (LinkNotFoundException e) {
            return "⚠️ Ссылка не найдена в списке отслеживаемых: " + normalizedUrl;
        } catch (ChatNotFoundException e) {
            return "❌ Ваш чат не зарегистрирован. Используйте /start.";
        } catch (ScrapperUnavailableException e) {
            return "⚠️ Сервис отслеживания временно недоступен. Попробуйте позже.";
        }
    }
}
