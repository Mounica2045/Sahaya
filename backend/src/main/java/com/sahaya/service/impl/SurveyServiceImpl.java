package com.sahaya.service.impl;

import com.sahaya.dto.ApiDtos;
import com.sahaya.entity.CommunitySurvey;
import com.sahaya.entity.SurveyQuestion;
import com.sahaya.entity.SurveyResponse;
import com.sahaya.exception.ConflictException;
import com.sahaya.exception.ResourceNotFoundException;
import com.sahaya.mapper.ApiMapper;
import com.sahaya.repository.CommunitySurveyRepository;
import com.sahaya.repository.SurveyQuestionRepository;
import com.sahaya.repository.SurveyResponseRepository;
import com.sahaya.service.EntityLookup;
import com.sahaya.service.SurveyService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class SurveyServiceImpl implements SurveyService {
    private final CommunitySurveyRepository surveys;
    private final SurveyQuestionRepository questions;
    private final SurveyResponseRepository responses;
    private final EntityLookup lookup;

    public SurveyServiceImpl(CommunitySurveyRepository surveys, SurveyQuestionRepository questions,
                             SurveyResponseRepository responses, EntityLookup lookup) {
        this.surveys = surveys;
        this.questions = questions;
        this.responses = responses;
        this.lookup = lookup;
    }

    @Override
    public Page<ApiDtos.SurveyResponseDto> surveys(Pageable pageable, boolean administrator) {
        return (administrator ? surveys.findAll(pageable) : surveys.findAllByStatus("PUBLISHED", pageable))
                .map(ApiMapper::toDto);
    }

    @Override
    public ApiDtos.SurveyResponseDto survey(UUID id, boolean administrator) {
        CommunitySurvey survey = lookup.survey(id);
        if (!administrator && !"PUBLISHED".equals(survey.getStatus())) {
            throw new ResourceNotFoundException("Survey", id);
        }
        return ApiMapper.toDto(survey);
    }

    @Override
    @Transactional
    public ApiDtos.SurveyResponseDto createSurvey(ApiDtos.SurveyRequest request) {
        return ApiMapper.toDto(surveys.save(new CommunitySurvey(request.title().trim(),
                request.description(), request.status())));
    }

    @Override
    @Transactional
    public ApiDtos.SurveyResponseDto updateSurvey(UUID id, ApiDtos.SurveyRequest request) {
        CommunitySurvey survey = lookup.survey(id);
        survey.update(request.title().trim(), request.description(), request.status());
        return ApiMapper.toDto(surveys.save(survey));
    }

    @Override
    @Transactional
    public void deleteSurvey(UUID id) {
        surveys.delete(lookup.survey(id));
    }

    @Override
    public Page<ApiDtos.QuestionResponse> questions(UUID surveyId, Pageable pageable, boolean administrator) {
        survey(surveyId, administrator);
        return questions.findAllBySurvey_Id(surveyId, pageable).map(ApiMapper::toDto);
    }

    @Override
    @Transactional
    public ApiDtos.QuestionResponse createQuestion(UUID surveyId, ApiDtos.QuestionRequest request) {
        CommunitySurvey survey = lookup.survey(surveyId);
        if ("CLOSED".equals(survey.getStatus())) {
            throw new ConflictException("Questions cannot be changed on a closed survey");
        }
        validateOptions(request);
        SurveyQuestion question = new SurveyQuestion(survey, request.prompt().trim(),
                request.questionType(), request.position(), encodeOptions(request));
        return ApiMapper.toDto(questions.save(question));
    }

    @Override
    @Transactional
    public ApiDtos.QuestionResponse updateQuestion(UUID surveyId, UUID questionId,
                                                    ApiDtos.QuestionRequest request) {
        CommunitySurvey survey = lookup.survey(surveyId);
        SurveyQuestion question = lookup.question(questionId);
        requireQuestionBelongsToSurvey(question, surveyId);
        if ("CLOSED".equals(survey.getStatus())) {
            throw new ConflictException("Questions cannot be changed on a closed survey");
        }
        validateOptions(request);
        question.update(survey, request.prompt().trim(), request.questionType(), request.position(),
                encodeOptions(request));
        return ApiMapper.toDto(questions.save(question));
    }

    @Override
    @Transactional
    public void deleteQuestion(UUID surveyId, UUID questionId) {
        lookup.survey(surveyId);
        SurveyQuestion question = lookup.question(questionId);
        requireQuestionBelongsToSurvey(question, surveyId);
        questions.delete(question);
    }

    @Override
    public Page<ApiDtos.SurveyAnswerResponse> answers(UUID surveyId, Pageable pageable) {
        lookup.survey(surveyId);
        return responses.findAllBySurvey_Id(surveyId, pageable).map(ApiMapper::toDto);
    }

    @Override
    @Transactional
    public ApiDtos.SurveyAnswerResponse submitAnswer(ApiDtos.SurveyAnswerRequest request, UUID respondentId) {
        CommunitySurvey survey = lookup.survey(request.surveyId());
        if (!"PUBLISHED".equals(survey.getStatus())) {
            throw new ConflictException("Responses can only be submitted to a published survey");
        }
        SurveyQuestion question = lookup.question(request.questionId());
        requireQuestionBelongsToSurvey(question, survey.getId());
        if ("MULTIPLE_CHOICE".equals(question.getQuestionType())
                && !question.getOptions().contains(request.answer().trim())) {
            throw new ConflictException("Answer must match one of the question choices");
        }
        if (!request.anonymous() && respondentId == null) {
            throw new ConflictException("Sign in is required for a non-anonymous response");
        }
        SurveyResponse response = new SurveyResponse(survey, question,
                request.anonymous() ? null : lookup.user(respondentId), request.answer().trim(),
                request.anonymous());
        return ApiMapper.toDto(responses.save(response));
    }

    @Override
    public ApiDtos.SurveyAnswerResponse answer(UUID id) {
        return ApiMapper.toDto(responses.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Survey response", id)));
    }

    @Override
    @Transactional
    public void deleteAnswer(UUID id) {
        responses.delete(responses.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Survey response", id)));
    }

    private void requireQuestionBelongsToSurvey(SurveyQuestion question, UUID surveyId) {
        if (!question.getSurvey().getId().equals(surveyId)) {
            throw new ResourceNotFoundException("Survey question", question.getId());
        }
    }

    private void validateOptions(ApiDtos.QuestionRequest request) {
        if ("MULTIPLE_CHOICE".equals(request.questionType())) {
            if (request.options() == null || request.options().size() < 2
                    || request.options().stream().map(String::trim).distinct().count() != request.options().size()
                    || request.options().stream().anyMatch(option -> option.contains("\n"))) {
                throw new ConflictException("Multiple-choice questions need at least two unique choices");
            }
        } else if (request.options() != null && !request.options().isEmpty()) {
            throw new ConflictException("Choices are only supported for multiple-choice questions");
        }
    }

    private String encodeOptions(ApiDtos.QuestionRequest request) {
        return request.options() == null || request.options().isEmpty()
                ? null : String.join("\n", request.options().stream().map(String::trim).toList());
    }
}
