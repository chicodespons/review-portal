package dev.dedycker.review.projects;

public class UnsupportedDesignTypeException extends RuntimeException{

    public UnsupportedDesignTypeException(String contentType) {
        super("Unsupported file type: " + contentType + ". Allowed: PNG, JPEG, WebP.");
    }
}
