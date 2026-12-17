package dev.dedycker.review.clients.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "review.magic-link")
record MagicLinkProperties(String baseUrl, Duration validity) {
}
