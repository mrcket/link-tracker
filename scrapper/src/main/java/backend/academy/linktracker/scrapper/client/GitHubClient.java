package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.client.response.GitHubIssueResponse;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class GitHubClient implements LinkChecker {

    private static final int PREVIEW_MAX = 200;

    private final GitHubApiClient apiClient;

    @Override
    public boolean supports(String url) {
        return url != null && url.contains("github.com");
    }

    @Override
    public Optional<LinkUpdateDetails> fetchUpdate(String url) {
        try {
            String[] ownerRepo = extractOwnerRepo(url);
            if (ownerRepo == null) {
                return Optional.empty();
            }
            List<GitHubIssueResponse> issues =
                    apiClient.getLatestIssues(ownerRepo[0], ownerRepo[1], "all", "created", "desc", 1);

            if (issues == null || issues.isEmpty()) {
                return Optional.empty();
            }

            GitHubIssueResponse latest = issues.getFirst();
            if (latest.createdAt() == null) {
                return Optional.empty();
            }

            Instant updatedAt = latest.createdAt().toInstant();
            String type = latest.isPullRequest() ? "PR" : "Issue";
            String author = latest.user() != null ? latest.user().login() : "unknown";
            String preview = truncate(stripHtml(latest.body()), PREVIEW_MAX);
            String description = String.format(
                    "[Новый %s] %s%nАвтор: %s%nСоздан: %s%nПревью: %s",
                    type, latest.title(), author, latest.createdAt(), preview);

            return Optional.of(new LinkUpdateDetails(updatedAt, description));
        } catch (Exception e) {
            log.atWarn().addKeyValue("url", url).setCause(e).log("Failed to fetch GitHub update");
            return Optional.empty();
        }
    }

    private String[] extractOwnerRepo(String url) {
        try {
            String path = URI.create(url).getPath();
            String[] parts = path.split("/");
            if (parts.length < 3) {
                return null;
            }
            String owner = parts[1];
            String repo = parts[2];
            if (owner.isBlank() || repo.isBlank()) {
                return null;
            }
            return new String[] {owner, repo};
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
