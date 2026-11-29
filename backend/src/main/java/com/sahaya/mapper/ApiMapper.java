package com.sahaya.mapper;

import com.sahaya.dto.ApiDtos;
import com.sahaya.entity.*;
import org.springframework.data.domain.Page;

public final class ApiMapper {
    private ApiMapper() {
    }

    public static ApiDtos.UserResponse toDto(User value) {
        return new ApiDtos.UserResponse(value.getId(), value.getFullName(), value.getEmail(),
                value.getRole(), value.isActive(), value.getCreatedAt());
    }

    public static ApiDtos.CategoryResponse toDto(LearningCategory value) {
        return new ApiDtos.CategoryResponse(value.getId(), value.getName(), value.getSlug(),
                value.getDescription());
    }

    public static ApiDtos.ResourceResponse toDto(LearningResource value) {
        return new ApiDtos.ResourceResponse(value.getId(), value.getCategory().getId(),
                value.getCategory().getName(), value.getTitle(), value.getSummary(),
                value.getContentUrl(), value.getResourceType(), value.isPublished(), value.getCreatedAt());
    }

    public static ApiDtos.SchemeResponse toDto(GovernmentScheme value) {
        return new ApiDtos.SchemeResponse(value.getId(), value.getName(), value.getSummary(),
                value.getEligibility(), value.getCategory(), value.getBenefits(),
                value.getRequiredDocuments(), value.getApplicationUrl(), value.isActive());
    }

    public static ApiDtos.SurveyResponseDto toDto(CommunitySurvey value) {
        return new ApiDtos.SurveyResponseDto(value.getId(), value.getTitle(), value.getDescription(),
                value.getStatus(), value.getCreatedAt());
    }

    public static ApiDtos.QuestionResponse toDto(SurveyQuestion value) {
        return new ApiDtos.QuestionResponse(value.getId(), value.getSurvey().getId(),
                value.getPrompt(), value.getQuestionType(), value.getPosition(), value.getOptions());
    }

    public static ApiDtos.SurveyAnswerResponse toDto(SurveyResponse value) {
        return new ApiDtos.SurveyAnswerResponse(value.getId(), value.getSurvey().getId(),
                value.getQuestion().getId(),
                value.getRespondent() == null ? null : value.getRespondent().getId(),
                value.getAnswer(), value.getSubmittedAt(), value.isAnonymous());
    }

    public static ApiDtos.ProgramResponse toDto(CommunityProgram value) {
        return new ApiDtos.ProgramResponse(value.getId(), value.getTitle(), value.getDescription(),
                value.getLocation(), value.getStartsAt(), value.getEndsAt());
    }

    public static ApiDtos.RegistrationResponse toDto(ProgramRegistration value) {
        return new ApiDtos.RegistrationResponse(value.getId(), value.getProgram().getId(),
                value.getProgram().getTitle(), value.getUser().getId(), value.getUser().getFullName(),
                value.getStatus(), value.getRegisteredAt());
    }

    public static ApiDtos.AttendanceResponse toDto(Attendance value) {
        return new ApiDtos.AttendanceResponse(value.getId(), value.getRegistration().getId(),
                value.isAttended(), value.getMarkedAt());
    }

    public static ApiDtos.FeedbackResponse toDto(Feedback value) {
        return new ApiDtos.FeedbackResponse(value.getId(), value.getProgram().getId(),
                value.getUser().getId(), value.getRating(), value.getComments(), value.getSubmittedAt());
    }

    public static ApiDtos.SavedResourceResponse toDto(SavedResource value) {
        return new ApiDtos.SavedResourceResponse(value.getId(), value.getUser().getId(),
                value.getResource().getId(), value.getResource().getTitle(), value.getSavedAt());
    }

    public static <E, D> ApiDtos.PageResponse<D> toPage(Page<E> page,
                                                        java.util.function.Function<E, D> mapper) {
        return new ApiDtos.PageResponse<>(page.getContent().stream().map(mapper).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(),
                page.isFirst(), page.isLast());
    }
}
