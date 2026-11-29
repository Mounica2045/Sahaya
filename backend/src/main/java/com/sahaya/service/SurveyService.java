package com.sahaya.service;

import com.sahaya.dto.ApiDtos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface SurveyService {
    Page<ApiDtos.SurveyResponseDto> surveys(Pageable pageable, boolean administrator);
    ApiDtos.SurveyResponseDto survey(UUID id, boolean administrator);
    ApiDtos.SurveyResponseDto createSurvey(ApiDtos.SurveyRequest request);
    ApiDtos.SurveyResponseDto updateSurvey(UUID id, ApiDtos.SurveyRequest request);
    void deleteSurvey(UUID id);
    Page<ApiDtos.QuestionResponse> questions(UUID surveyId, Pageable pageable, boolean administrator);
    ApiDtos.QuestionResponse createQuestion(UUID surveyId, ApiDtos.QuestionRequest request);
    ApiDtos.QuestionResponse updateQuestion(UUID surveyId, UUID questionId, ApiDtos.QuestionRequest request);
    void deleteQuestion(UUID surveyId, UUID questionId);
    Page<ApiDtos.SurveyAnswerResponse> answers(UUID surveyId, Pageable pageable);
    ApiDtos.SurveyAnswerResponse submitAnswer(ApiDtos.SurveyAnswerRequest request, UUID respondentId);
    ApiDtos.SurveyAnswerResponse answer(UUID id);
    void deleteAnswer(UUID id);
}
