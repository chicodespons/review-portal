package dev.dedycker.review.projects.internal;

import dev.dedycker.review.projects.DesignId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name= "designs")
public class Design {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID projectId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false)
    private String originalFilename;

    @Column(nullable = false, length = 100)
    private String contentType;

    private long sizeBytes;

    @Column(nullable = false, length = 100, unique = true)
    private String storageKey;

    @Column(nullable = false)
    private Instant uploadedAt;

    protected Design () {

    }

    public Design(UUID projectId,  String title, String originalFilename, String contentType, long sizeBytes, String storageKey) {
        this.id = UUID.randomUUID();
        this.projectId = projectId;
        this.title = title;
        this.originalFilename = originalFilename;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.storageKey = storageKey;
        this.uploadedAt = Instant.now();
    }

    public DesignId designId() {
        return new DesignId(id);
    }

    public UUID getId() {
        return id;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public String getTitle() { return title; }
    public String getOriginalFilename() { return originalFilename; }
    public String getContentType() { return contentType; }
    public long getSizeBytes() { return sizeBytes; }
    public String getStorageKey() { return storageKey; }
    public Instant getUploadedAt() { return uploadedAt; }

}
