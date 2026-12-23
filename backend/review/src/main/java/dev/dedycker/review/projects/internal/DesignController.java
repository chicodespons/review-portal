package dev.dedycker.review.projects.internal;

import dev.dedycker.review.projects.DesignDetails;
import dev.dedycker.review.projects.DesignId;
import dev.dedycker.review.projects.DesignManagement;
import dev.dedycker.review.projects.ProjectId;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
public class DesignController {

    private final DesignManagement designs;

    DesignController(DesignManagement designs) {
        this.designs = designs;
    }

    @PostMapping(path= "/api/projects/{projectId}/designs",
    consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<DesignDetails> upload(@PathVariable UUID projectId,
                                         @RequestParam("file") MultipartFile file,
                                         @RequestParam(value = "title", required = false) String title) throws IOException {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        String filename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "design";
        String effectiveTitle = (title == null || title.isBlank()) ? filename: title;

        DesignDetails created = designs.upload(
                new ProjectId(projectId),
                effectiveTitle,
                filename,
                file.getContentType(),
                file.getSize(),
                file.getInputStream());

        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/designs/{id}")
                .buildAndExpand(created.id().value())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/api/projects/{projectId}/designs")
    List<DesignDetails> findByProject(@PathVariable UUID projectId) {
        return designs.findByProject(new ProjectId(projectId));
    }

    @GetMapping("api/designs/{id}")
    ResponseEntity<DesignDetails> findById(@PathVariable UUID id) {
        return ResponseEntity.of(designs.findById(new DesignId(id)));
    }

    @GetMapping("/api/designs/{id}/content")
    ResponseEntity<Resource> content(@PathVariable UUID id) {
        return designs.loadContent(new DesignId(id))
                .filter(content -> content.resource().exists())
                .map(content -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(content.contentType()))
                        .body(content.resource()))
                .orElse(ResponseEntity.notFound().build());
    }
}
