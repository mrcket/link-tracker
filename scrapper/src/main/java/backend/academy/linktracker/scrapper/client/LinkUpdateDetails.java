package backend.academy.linktracker.scrapper.client;

import java.time.Instant;

public record LinkUpdateDetails(
        Instant updatedAt,
        String description) {}
