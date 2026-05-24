package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.client.response.StackOverflowAnswer;
import backend.academy.linktracker.scrapper.client.response.StackOverflowAnswersResponse;
import backend.academy.linktracker.scrapper.client.response.StackOverflowApiResponse;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import java.net.URI;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class StackOverflowClient implements LinkChecker {

    private static final int PREVIEW_MAX = 200;

    private final StackOverflowApiClient apiClient;
    private final StackoverflowProperties properties;

    @Override
    public boolean supports(String url) {
        return url != null && url.contains("stackoverflow.com");
    }

    @Override
    public Optional<LinkUpdateDetails> fetchUpdate(String url) {
        try {
            String questionId = extractQuestionId(url);
            if (questionId == null) {
                return Optional.empty();
            }

            StackOverflowApiResponse questionResp = apiClient.getQuestion(
                    questionId, "stackoverflow", properties.getKey(), properties.getAccessToken());
            if (questionResp.items() == null || questionResp.items().isEmpty()) {
                return Optional.empty();
            }
            String questionTitle = questionResp.items().getFirst().title();

            StackOverflowAnswersResponse answersResp = apiClient.getAnswers(
                    questionId,
                    "stackoverflow",
                    "desc",
                    "creation",
                    1,
                    properties.getKey(),
                    properties.getAccessToken());

            if (answersResp.items() == null || answersResp.items().isEmpty()) {
                return Optional.empty();
            }

            StackOverflowAnswer answer = answersResp.items().getFirst();
            Instant updatedAt = Instant.ofEpochSecond(answer.creationDate());
            String author = answer.owner() != null ? answer.owner().displayName() : "unknown";
            String preview = truncate(stripHtml(answer.body()), PREVIEW_MAX);
            String description = String.format(
                    "[Новый ответ] Вопрос: %s%nАвтор: %s%nВремя: %s%nПревью: %s",
                    questionTitle, author, updatedAt, preview);

            return Optional.of(new LinkUpdateDetails(updatedAt, description));
        } catch (Exception e) {
            log.atWarn().addKeyValue("url", url).setCause(e).log("Failed to fetch StackOverflow update");
            return Optional.empty();
        }
    }

    private String extractQuestionId(String url) {
        try {
            String path = URI.create(url).getPath();
            String[] parts = path.split("/");
            for (int i = 0; i < parts.length - 1; i++) {
                if ("questions".equals(parts[i])) {
                    String id = parts[i + 1];
                    if (!id.isBlank()) {
                        return id;
                    }
                }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    static String stripHtml(String text) {
        if (text == null) return "";
        return text.replaceAll("<[^>]+>", "").trim();
    }

    static String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen);
    }
}
