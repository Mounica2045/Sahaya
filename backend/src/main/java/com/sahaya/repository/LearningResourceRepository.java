package com.sahaya.repository;

import com.sahaya.entity.LearningResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface LearningResourceRepository extends JpaRepository<LearningResource, UUID> {
    Page<LearningResource> findAllBy(Pageable pageable);
    Page<LearningResource> findAllByPublishedTrue(Pageable pageable);
}
