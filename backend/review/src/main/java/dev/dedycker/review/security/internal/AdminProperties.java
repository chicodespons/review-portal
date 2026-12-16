package dev.dedycker.review.security.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "review.admin")
public record AdminProperties(String email, String password) {
}
