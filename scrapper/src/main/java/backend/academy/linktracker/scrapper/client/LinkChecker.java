package backend.academy.linktracker.scrapper.client;

import java.util.Optional;

public interface LinkChecker {
    boolean supports(String url);

    Optional<LinkUpdateDetails> fetchUpdate(String url);
}
