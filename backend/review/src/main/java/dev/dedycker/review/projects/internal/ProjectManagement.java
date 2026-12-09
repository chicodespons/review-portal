package dev.dedycker.review.projects.internal;

import dev.dedycker.review.projects.ProjectDetails;
import dev.dedycker.review.projects.ProjectId;
import dev.dedycker.review.projects.Projects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProjectManagement implements Projects {

    private final ProjectRepository projectRepository;

    ProjectManagement(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    @Transactional
    public ProjectDetails create(String name, String description) {
        Project project = new Project(name, description);
        projectRepository.save(project);
        return toDetails(project);
  }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectDetails> findAll() {
        return projectRepository.findAll().stream()
                .map(this::toDetails)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectDetails> findById(ProjectId id) {
        return projectRepository.findById(id.value()).map(this::toDetails);
    }


    private ProjectDetails toDetails(Project project) {
        return new ProjectDetails(
                project.projectId(),
                project.getName(),
                project.getDescription(),
                project.getStatus().name(),
                project.getCreatedAt());
    }
}
