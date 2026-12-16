package dev.dedycker.review.projects;

import java.time.Instant;

public record DesignDetails(
        DesignId id,
        ProjectId projectId,
        String title,
        String originalFilename,
        String contentType,
        long sizeBytes,
        Instant uploadedAt
) {
}
