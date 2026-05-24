package backend.academy.linktracker.scrapper.client;

import java.time.Instant;
import java.util.Optional;

public interface LinkChecker {
    boolean supports(String url);

    Optional<Instant> fetchLastUpdated(String url);
}
