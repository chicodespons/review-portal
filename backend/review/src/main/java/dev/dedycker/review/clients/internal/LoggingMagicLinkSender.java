package dev.dedycker.review.clients.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
class LoggingMagicLinkSender implements MagicLinkSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingMagicLinkSender.class);

    @Override
    public void send(String email, String name, String link) {
        log.info("Magic link voor {} <{}>: {}", email, name, link);
    }
}
