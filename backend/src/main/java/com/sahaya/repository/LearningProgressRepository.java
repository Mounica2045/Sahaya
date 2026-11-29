package com.sahaya.repository;

import com.sahaya.entity.LearningProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LearningProgressRepository extends JpaRepository<LearningProgress, UUID> {
    List<LearningProgress> findAllByUser_IdOrderByCompletedAtDesc(UUID userId);
    Optional<LearningProgress> findByUser_IdAndResource_Id(UUID userId, UUID resourceId);
}
