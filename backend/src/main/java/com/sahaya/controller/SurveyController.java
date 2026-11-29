package com.sahaya.controller;

import com.sahaya.dto.ApiDtos;
import com.sahaya.mapper.ApiMapper;
import com.sahaya.service.SurveyService;
import com.sahaya.security.SahayaPrincipal;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class SurveyController {
    private final SurveyService surveys;

    public SurveyController(SurveyService surveys) {
        this.surveys = surveys;
    }

    @GetMapping("/surveys")
    public ApiDtos.PageResponse<ApiDtos.SurveyResponseDto> listSurveys(
            @AuthenticationPrincipal(errorOnInvalidType = false) SahayaPrincipal principal,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ApiMapper.toPage(surveys.surveys(pageable, isAdministrator(principal)), value -> value);
    }

    @GetMapping("/surveys/{surveyId}")
    public ApiDtos.SurveyResponseDto getSurvey(@PathVariable UUID surveyId,
            @AuthenticationPrincipal(errorOnInvalidType = false) SahayaPrincipal principal) {
        return surveys.survey(surveyId, isAdministrator(principal));
    }

    @PostMapping("/surveys")
    public ResponseEntity<ApiDtos.SurveyResponseDto> createSurvey(
            @Valid @RequestBody ApiDtos.SurveyRequest request) {
        ApiDtos.SurveyResponseDto created = surveys.createSurvey(request);
        return created("/api/surveys/", created.id(), created);
    }

    @PutMapping("/surveys/{surveyId}")
    public ApiDtos.SurveyResponseDto updateSurvey(@PathVariable UUID surveyId,
            @Valid @RequestBody ApiDtos.SurveyRequest request) {
        return surveys.updateSurvey(surveyId, request);
    }

    @DeleteMapping("/surveys/{surveyId}")
    public ResponseEntity<Void> deleteSurvey(@PathVariable UUID surveyId) {
        surveys.deleteSurvey(surveyId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/surveys/{surveyId}/questions")
    public ApiDtos.PageResponse<ApiDtos.QuestionResponse> listQuestions(
            @PathVariable UUID surveyId,
            @AuthenticationPrincipal(errorOnInvalidType = false) SahayaPrincipal principal,
            @PageableDefault(size = 50, sort = "position") Pageable pageable) {
        return ApiMapper.toPage(surveys.questions(surveyId, pageable, isAdministrator(principal)), value -> value);
    }

    @PostMapping("/surveys/{surveyId}/questions")
    public ResponseEntity<ApiDtos.QuestionResponse> createQuestion(@PathVariable UUID surveyId,
            @Valid @RequestBody ApiDtos.QuestionRequest request) {
        ApiDtos.QuestionResponse created = surveys.createQuestion(surveyId, request);
        return created("/api/surveys/" + surveyId + "/questions/", created.id(), created);
    }

    @PutMapping("/surveys/{surveyId}/questions/{questionId}")
    public ApiDtos.QuestionResponse updateQuestion(@PathVariable UUID surveyId,
            @PathVariable UUID questionId, @Valid @RequestBody ApiDtos.QuestionRequest request) {
        return surveys.updateQuestion(surveyId, questionId, request);
    }

    @DeleteMapping("/surveys/{surveyId}/questions/{questionId}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable UUID surveyId,
                                               @PathVariable UUID questionId) {
        surveys.deleteQuestion(surveyId, questionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/surveys/{surveyId}/responses")
    public ApiDtos.PageResponse<ApiDtos.SurveyAnswerResponse> listAnswers(
            @PathVariable UUID surveyId,
            @PageableDefault(size = 20, sort = "submittedAt") Pageable pageable) {
        return ApiMapper.toPage(surveys.answers(surveyId, pageable), value -> value);
    }

    @PostMapping("/survey-responses")
    public ResponseEntity<ApiDtos.SurveyAnswerResponse> submitAnswer(
            @AuthenticationPrincipal(errorOnInvalidType = false) SahayaPrincipal principal,
            @Valid @RequestBody ApiDtos.SurveyAnswerRequest request) {
        if (principal == null && !request.anonymous()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in to submit a non-anonymous response");
        }
        ApiDtos.SurveyAnswerResponse created = surveys.submitAnswer(request,
                principal == null ? null : principal.id());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/survey-responses/{responseId}")
    public ApiDtos.SurveyAnswerResponse getAnswer(@PathVariable UUID responseId) {
        return surveys.answer(responseId);
    }

    @DeleteMapping("/survey-responses/{responseId}")
    public ResponseEntity<Void> deleteAnswer(@PathVariable UUID responseId) {
        surveys.deleteAnswer(responseId);
        return ResponseEntity.noContent().build();
    }

    private <T> ResponseEntity<T> created(String path, UUID id, T body) {
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(path).path("{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).body(body);
    }

    private boolean isAdministrator(SahayaPrincipal principal) {
        return principal != null && principal.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
