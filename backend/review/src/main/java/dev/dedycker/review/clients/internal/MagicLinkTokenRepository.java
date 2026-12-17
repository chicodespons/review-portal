package dev.dedycker.review.clients.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

interface MagicLinkTokenRepository extends JpaRepository<MagicLinkToken, UUID> {

    Optional<MagicLinkToken> findByTokenHash(String tokenHash);

    @Modifying
    @Query("""
            update MagicLinkToken t
              set t.usedAt = :now
            where t.tokenHash = :tokenHash
              and t.usedAt is null
              and t.expiresAt > :now
        """)
    int markUsed(@Param("tokenHash") String tokenHash, @Param("now") Instant now);
}
