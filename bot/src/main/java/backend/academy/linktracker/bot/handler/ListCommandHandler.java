package backend.academy.linktracker.bot.handler;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.exception.ChatNotFoundException;
import backend.academy.linktracker.bot.exception.ScrapperUnavailableException;
import backend.academy.linktracker.common.dto.LinkResponse;
import backend.academy.linktracker.common.dto.ListLinksResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ListCommandHandler implements CommandHandler {
    private static final String COMMAND = "/list";
    private final ScrapperClient scrapperClient;

    @Override
    public boolean supports(String command) {
        return COMMAND.equalsIgnoreCase(command);
    }

    @Override
    public String handle(Long chatId, String args) {
        // Извлекаем опциональный тег (первое слово после команды, если есть)
        String tag = null;
        if (args != null && !args.isBlank()) {
            tag = args.trim().split("\\s+")[0]; // берём только первый токен
        }

        try {
            ListLinksResponse response = scrapperClient.getLinks(chatId, tag);
            List<LinkResponse> links = response.getLinks();

            if (links == null || links.isEmpty()) {
                if (tag != null) {
                    return "📭 Нет отслеживаемых ссылок с тегом «" + tag + "».";
                } else {
                    return "📭 У вас пока нет отслеживаемых ссылок.";
                }
            }

            StringBuilder sb = new StringBuilder("📋 **Отслеживаемые ссылки**");
            if (tag != null) {
                sb.append(" (тег: «").append(tag).append("»)");
            }
            sb.append(":\n\n");

            int index = 1;
            for (LinkResponse link : links) {
                sb.append(index++).append(". ").append(escapeMarkdown(link.getUrl()));
                if (link.getTags() != null && !link.getTags().isEmpty()) {
                    sb.append("  [").append(String.join(", ", link.getTags())).append("]");
                }
                sb.append("\n");
            }

            return sb.toString();
        } catch (ChatNotFoundException e) {
            return "❌ Ваш чат не зарегистрирован. Используйте /start.";
        } catch (ScrapperUnavailableException e) {
            return "⚠️ Сервис отслеживания временно недоступен. Попробуйте позже.";
        }
    }

    /**
     * Экранирование специальных символов Markdown, чтобы Telegram правильно отображал URL.
     */
    private String escapeMarkdown(String text) {
        return text.replace("_", "\\_")
            .replace("*", "\\*")
            .replace("[", "\\[")
            .replace("`", "\\`");
    }
}
