package com.sahaya.repository;

import com.sahaya.entity.ProgramRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ProgramRegistrationRepository extends JpaRepository<ProgramRegistration, UUID> {
    boolean existsByProgram_IdAndUser_Id(UUID programId, UUID userId);
    boolean existsByProgram_IdAndUser_IdAndIdNot(UUID programId, UUID userId, UUID id);
    Page<ProgramRegistration> findAllBy(Pageable pageable);
    Page<ProgramRegistration> findAllByUser_Id(UUID userId, Pageable pageable);
}
