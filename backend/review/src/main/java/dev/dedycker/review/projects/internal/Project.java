package dev.dedycker.review.projects.internal;

import dev.dedycker.review.projects.ProjectId;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

import static dev.dedycker.review.projects.internal.ProjectStatus.ACTIVE;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    private UUID id;

    @Column(nullable = false, length = 200)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProjectStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    protected Project() {
    }

    public Project(String name, String description) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.description = description;
        this.status = ACTIVE;
        this.createdAt = Instant.now();
    }

    public ProjectId projectId() {
        return new ProjectId(id);
    }

    public void archive() {
        this.status = ProjectStatus.ARCHIVED;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
