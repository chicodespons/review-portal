package dev.dedycker.review.storage.internal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


class LocalFileStorageTest {

    @TempDir
    Path tempDir;

    LocalFileStorage storage;

    @BeforeEach
    void setUp() throws IOException {
        storage = new LocalFileStorage( new StorageProperties(tempDir));
    }

    @Test
    void storesAndLoadsFile() throws IOException {
        String key = storage.store(input("hello"));

        assertThat(storage.load(key).getContentAsString(StandardCharsets.UTF_8))
                .isEqualTo("hello");
    }

    @Test
    void deletesFile() {
        String key = storage.store(input("hello"));
        storage.delete(key);
        assertThat(storage.load(key).exists()).isFalse();
    }

    @Test
    void rejectsKeysOutsideRoot() {
        assertThatThrownBy(() -> storage.load("../secret.txt"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static ByteArrayInputStream input(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }


}