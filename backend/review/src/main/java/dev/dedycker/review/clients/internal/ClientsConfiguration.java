package dev.dedycker.review.clients.internal;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(MagicLinkProperties.class)
public class ClientsConfiguration {
}
