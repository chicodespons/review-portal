package dev.dedycker.review.projects;

import dev.dedycker.review.projects.internal.Project;
import dev.dedycker.review.projects.internal.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProjectManagement   {

    private final ProjectRepository projectRepository;

    ProjectManagement(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Transactional
    public ProjectDetails create(String name, String description) {
        Project project = new Project(name, description);
        projectRepository.save(project);
        return toDetails(project);
  }

    @Transactional(readOnly = true)
    public List<ProjectDetails> findAll() {
        return projectRepository.findAll().stream()
                .map(this::toDetails)
                .toList();
    }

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
