package com.sahaya.repository;

import com.sahaya.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface FeedbackRepository extends JpaRepository<Feedback, UUID> {
    boolean existsByProgram_IdAndUser_Id(UUID programId, UUID userId);
    boolean existsByProgram_IdAndUser_IdAndIdNot(UUID programId, UUID userId, UUID id);
    Page<Feedback> findAllBy(Pageable pageable);
}
