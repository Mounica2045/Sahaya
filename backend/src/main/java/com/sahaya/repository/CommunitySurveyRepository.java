package com.sahaya.repository;

import com.sahaya.entity.CommunitySurvey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CommunitySurveyRepository extends JpaRepository<CommunitySurvey, UUID> {
    Page<CommunitySurvey> findAllBy(Pageable pageable);
    Page<CommunitySurvey> findAllByStatus(String status, Pageable pageable);
}
