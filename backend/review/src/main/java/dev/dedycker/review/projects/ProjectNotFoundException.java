package dev.dedycker.review.projects;

public class ProjectNotFoundException extends RuntimeException {

    public ProjectNotFoundException(ProjectId id) {
        super("Project not found: " + id.value());
    }


}
