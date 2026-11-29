package com.sahaya.repository;

import com.sahaya.entity.CommunityProgram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CommunityProgramRepository extends JpaRepository<CommunityProgram, UUID> {
    Page<CommunityProgram> findAllBy(Pageable pageable);
}
