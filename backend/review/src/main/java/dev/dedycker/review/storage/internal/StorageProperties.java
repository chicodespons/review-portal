package dev.dedycker.review.storage.internal;


import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties(prefix = "review.storage")
record StorageProperties(Path root) {

}