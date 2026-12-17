package dev.dedycker.review.clients.internal;

interface MagicLinkSender {

    void send(String email, String name, String link);
}
