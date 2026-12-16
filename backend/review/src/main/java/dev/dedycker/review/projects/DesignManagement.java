package dev.dedycker.review.projects;

import dev.dedycker.review.projects.internal.Design;
import dev.dedycker.review.projects.internal.DesignRepository;
import dev.dedycker.review.projects.internal.ProjectRepository;
import dev.dedycker.review.storage.FileStorage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class DesignManagement {

    private static final Set<String> ALLOWED_TYPES = Set.of("image/png",  "image/jpeg", "image/webp");

    private final DesignRepository designRepository;
    private final ProjectRepository projectRepository;
    private final FileStorage fileStorage;

    DesignManagement(DesignRepository designRepository, ProjectRepository projectRepository, FileStorage fileStorage) {

        this.designRepository = designRepository;
        this.projectRepository = projectRepository;
        this.fileStorage = fileStorage;
    }

    @Transactional
    public DesignDetails upload(ProjectId projectId,
                                String title,
                                String originalFilename,
                                String contentType,
                                long sizeBytes,
                                InputStream content) {
        if (!projectRepository.existsById(projectId.value())) {
            throw new ProjectNotFoundException(projectId);
        }

        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new UnsupportedDesignTypeException(contentType);
        }

        String storageKey = fileStorage.store(content);
        try {
            Design design = new Design(projectId.value(), title, originalFilename,
                    contentType, sizeBytes, storageKey);
            designRepository.saveAndFlush(design);
            return toDetails(design);
        } catch (RuntimeException e) {
            fileStorage.delete(storageKey);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public List<DesignDetails> findByProject(ProjectId projectId) {
        return designRepository.findByProjectIdOrderByUploadedAtAsc(projectId.value()).stream()
                .map(this::toDetails)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<DesignDetails> findById(DesignId designId) {
        return designRepository.findById(designId.value())
                .map(this::toDetails);
    }

    @Transactional(readOnly = true)
    public Optional<DesignContent> loadContent(DesignId designId) {
        return designRepository.findById(designId.value())
                .map(design -> new DesignContent(
                        fileStorage.load(design.getStorageKey()),
                        design.getContentType()));
    }

    private DesignDetails toDetails(Design design) {

        return new DesignDetails(
                design.designId(),
                new ProjectId(design.getProjectId()),
                design.getTitle(),
                design.getOriginalFilename(),
                design.getContentType(),
                design.getSizeBytes(),
                design.getUploadedAt()
        );
    }


}
