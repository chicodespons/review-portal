package dev.dedycker.review.projects;

import java.util.List;
import java.util.Optional;

public interface Projects {

    ProjectDetails create(String name, String description);

    List<ProjectDetails> findAll();

    Optional<ProjectDetails> findById(ProjectId id);
}
