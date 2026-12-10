package dev.dedycker.review.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

public interface FileStorage {

    String store(InputStream content);
    Resource load(String key);
    void delete(String key);
}
