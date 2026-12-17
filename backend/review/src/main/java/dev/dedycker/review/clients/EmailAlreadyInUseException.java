package dev.dedycker.review.clients;

public class EmailAlreadyInUseException extends RuntimeException {

    public EmailAlreadyInUseException(String email) {
        super("A client with email " + email + " already exists");
    }
}