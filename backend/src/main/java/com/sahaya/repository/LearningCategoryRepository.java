package com.sahaya.repository;

import com.sahaya.entity.LearningCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface LearningCategoryRepository extends JpaRepository<LearningCategory, UUID> {
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, UUID id);
    Page<LearningCategory> findAllBy(Pageable pageable);
}
