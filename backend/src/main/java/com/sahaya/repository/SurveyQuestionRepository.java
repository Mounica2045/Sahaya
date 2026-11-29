package com.sahaya.repository;

import com.sahaya.entity.SurveyQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface SurveyQuestionRepository extends JpaRepository<SurveyQuestion, UUID> {
    Page<SurveyQuestion> findAllBySurvey_Id(UUID surveyId, Pageable pageable);
}
