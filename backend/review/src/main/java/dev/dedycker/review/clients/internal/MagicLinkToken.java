package dev.dedycker.review.clients.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "magic_link_tokens")
class MagicLinkToken {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID clientId;

    @Column(nullable = false, length = 64, unique = true)
    private String tokenHash;

    @Column(nullable = false)
    private Instant expiresAt;

    private Instant usedAt;

    @Column(nullable = false)
    private Instant createdAt;

    protected MagicLinkToken() {}

    MagicLinkToken(UUID clientId, String tokenHash, Instant expiresAt) {
        this.id = UUID.randomUUID();
        this.clientId = clientId;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.createdAt = Instant.now();
    }

    UUID getClientId() {
        return clientId;
    }
}
