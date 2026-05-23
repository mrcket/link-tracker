package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.client.response.GitHubRepoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class GitHubClient implements LinkChecker {

    private final GitHubApiClient apiClient;

    @Override
    public boolean supports(String url) {
        return url != null && url.contains("github.com");
    }

    @Override
    public Optional<Instant> fetchLastUpdated(String url) {
        try {
            String[] ownerRepo = extractOwnerRepo(url);
            if (ownerRepo == null) {
                return Optional.empty();
            }
            GitHubRepoResponse response = apiClient.getRepository(ownerRepo[0], ownerRepo[1]);
            Instant pushed = response.pushedAt() != null ? response.pushedAt().toInstant() : null;
            Instant updated = response.updatedAt() != null ? response.updatedAt().toInstant() : null;

            if (pushed == null) return Optional.ofNullable(updated);
            if (updated == null) return Optional.of(pushed);
            return Optional.of(pushed.isAfter(updated) ? pushed : updated);
        } catch (Exception e) {
            log.atWarn()
                .addKeyValue("url", url)
                .setCause(e)
                .log("Failed to fetch GitHub repo info");
            return Optional.empty();
        }
    }

    // Returns [owner, repo] or null if URL can't be parsed
    private String[] extractOwnerRepo(String url) {
        try {
            String path = URI.create(url).getPath();
            // path = "/owner/repo" or "/owner/repo/..."
            String[] parts = path.split("/");
            if (parts.length < 3) {
                return null;
            }
            String owner = parts[1];
            String repo = parts[2];
            if (owner.isBlank() || repo.isBlank()) {
                return null;
            }
            return new String[]{owner, repo};
        } catch (Exception e) {
            return null;
        }
    }
}
