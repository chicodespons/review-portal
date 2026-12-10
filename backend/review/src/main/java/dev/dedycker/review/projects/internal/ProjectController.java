package dev.dedycker.review.projects.internal;

import dev.dedycker.review.projects.ProjectDetails;
import dev.dedycker.review.projects.ProjectId;
import dev.dedycker.review.projects.ProjectManagement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/projects")
class ProjectController {

    private final ProjectManagement projects;

    public ProjectController(ProjectManagement projects) {
        this.projects = projects;
    }

    record CreateProjectRequest(
            @NotBlank @Size(max = 200) String name,
            String description) {
    }

    @PostMapping
    ResponseEntity<ProjectDetails> createProject(@Valid @RequestBody CreateProjectRequest request) {
        ProjectDetails created = projects.create(request.name(), request.description());

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id().value())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    List<ProjectDetails> findAll() {
        return projects.findAll();
    }

    @GetMapping("/{id}")
    ResponseEntity<ProjectDetails> findById(@PathVariable UUID id) {
        return ResponseEntity.of(projects.findById(new ProjectId(id)));

    }

}
