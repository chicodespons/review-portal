package dev.dedycker.review.projects.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
interface ProjectRepository extends JpaRepository<Project, UUID> {

}
