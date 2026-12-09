package dev.dedycker.review.projects;

import java.time.Instant;

public record ProjectDetails(ProjectId id, String name, String description, String status, Instant createdAt) {
}
