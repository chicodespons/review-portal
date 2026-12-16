package dev.dedycker.review.projects.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DesignRepository extends JpaRepository<Design, UUID> {

    List<Design> findByProjectIdOrderByUploadedAtAsc(UUID projectId);
    


}
