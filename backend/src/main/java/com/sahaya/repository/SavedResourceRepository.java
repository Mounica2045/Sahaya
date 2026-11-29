package com.sahaya.repository;

import com.sahaya.entity.SavedResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface SavedResourceRepository extends JpaRepository<SavedResource, UUID> {
    boolean existsByUser_IdAndResource_Id(UUID userId, UUID resourceId);
    Page<SavedResource> findAllBy(Pageable pageable);
    Page<SavedResource> findAllByUser_Id(UUID userId, Pageable pageable);
}
