package dev.dedycker.review.clients;

import java.time.Instant;

public record ClientDetails(ClientId id, String name, String email, Instant createdAt) {
}


