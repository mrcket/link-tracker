package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.client.response.StackOverflowApiResponse;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class StackOverflowClient implements LinkChecker {

    private final StackOverflowApiClient apiClient;
    private final StackoverflowProperties properties;

    @Override
    public boolean supports(String url) {
        return url != null && url.contains("stackoverflow.com");
    }

    @Override
    public Optional<Instant> fetchLastUpdated(String url) {
        try {
            String questionId = extractQuestionId(url);
            if (questionId == null) {
                return Optional.empty();
            }
            StackOverflowApiResponse response = apiClient.getQuestion(
                questionId,
                "stackoverflow",
                properties.getKey(),
                properties.getAccessToken()
            );
            if (response.items() == null || response.items().isEmpty()) {
                return Optional.empty();
            }
            long epochSeconds = response.items().getFirst().lastActivityDate();
            return Optional.of(Instant.ofEpochSecond(epochSeconds));
        } catch (Exception e) {
            log.atWarn()
                .addKeyValue("url", url)
                .setCause(e)
                .log("Failed to fetch StackOverflow question info");
            return Optional.empty();
        }
    }

    // Returns the question ID string or null if URL can't be parsed
    private String extractQuestionId(String url) {
        try {
            String path = URI.create(url).getPath();
            // path = "/questions/{id}/title" or "/questions/{id}"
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
}
