package com.sahaya.repository;

import com.sahaya.entity.GovernmentScheme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface GovernmentSchemeRepository extends JpaRepository<GovernmentScheme, UUID> {
    Page<GovernmentScheme> findAllBy(Pageable pageable);
    Page<GovernmentScheme> findAllByActiveTrue(Pageable pageable);
    java.util.Optional<GovernmentScheme> findByIdAndActiveTrue(UUID id);
}
