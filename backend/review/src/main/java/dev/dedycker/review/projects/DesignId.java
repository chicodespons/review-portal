package dev.dedycker.review.projects;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.UUID;

public record DesignId(@JsonValue UUID value) {
}
