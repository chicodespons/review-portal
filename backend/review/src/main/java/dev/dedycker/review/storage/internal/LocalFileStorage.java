package dev.dedycker.review.storage.internal;

import dev.dedycker.review.storage.FileStorage;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Component
class LocalFileStorage implements FileStorage {

    private final Path root;

     LocalFileStorage(StorageProperties properties) throws IOException {
        this.root = properties.root().toAbsolutePath().normalize();
        Files.createDirectories(this.root);
    }

    @Override
    public String store(InputStream content) {
        String key = UUID.randomUUID().toString();
        try (content) {
            Files.copy(content, safePath(key));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not store file", e);
        }
        return key;
    }

    @Override
    public Resource load(String key) {
        return new FileSystemResource(safePath(key));
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(safePath(key));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not delete file " + key, e);
        }
    }

    private Path safePath(String key) {
        Path file = root.resolve(key).normalize();
        if (!file.startsWith(root)) {
            throw new IllegalArgumentException("Invalid storage key: " + key);
        }
        return file;
    }
}
