package com.sahaya.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.time.Instant;
import java.util.UUID;

/**
 * Request and response shapes used by the REST API.
 * Nested records keep related transport types together without exposing entities.
 */
public final class ApiDtos {
    private ApiDtos() {
    }

    public record UserRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Pattern(regexp = "ADMIN|COMMUNITY_MEMBER|VOLUNTEER") String role,
            Boolean active
    ) { }

    public record UserResponse(UUID id, String fullName, String email, String role,
                               boolean active, Instant createdAt) { }

    public record CategoryRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*") @Size(max = 120) String slug,
            @Size(max = 500) String description
    ) { }

    public record CategoryResponse(UUID id, String name, String slug, String description) { }

    public record ResourceRequest(
            @NotNull UUID categoryId,
            @NotBlank @Size(max = 180) String title,
            @NotBlank @Size(max = 1000) String summary,
            @URL @Size(max = 2048) String contentUrl,
            @NotBlank @Pattern(regexp = "ARTICLE|VIDEO|GUIDE|COURSE") String resourceType,
            boolean published
    ) { }

    public record ResourceResponse(UUID id, UUID categoryId, String categoryName, String title,
                                   String summary, String contentUrl, String resourceType,
                                   boolean published, Instant createdAt) { }

    public record SchemeRequest(
            @NotBlank @Size(max = 180) String name,
            @NotBlank @Size(max = 1500) String summary,
            @Size(max = 2000) String eligibility,
            @Size(max = 100) String category,
            @Size(max = 4000) String benefits,
            @Size(max = 4000) String requiredDocuments,
            @URL @Size(max = 2048) String applicationUrl,
            Boolean active
    ) { }

    public record SchemeResponse(UUID id, String name, String summary, String eligibility,
                                 String category, String benefits, String requiredDocuments,
                                 String applicationUrl, boolean active) { }

    public record SurveyRequest(
            @NotBlank @Size(max = 180) String title,
            @Size(max = 1000) String description,
            @NotBlank @Pattern(regexp = "DRAFT|PUBLISHED|CLOSED") String status
    ) { }

    public record SurveyResponseDto(UUID id, String title, String description, String status,
                                    Instant createdAt) { }

    public record QuestionRequest(
            @NotBlank @Size(max = 1000) String prompt,
            @NotBlank @Pattern(regexp = "TEXT|MULTIPLE_CHOICE|YES_NO|RATING") String questionType,
            @Positive int position,
            @Size(max = 10) java.util.List<@NotBlank @Size(max = 200) String> options
    ) { }

    public record QuestionResponse(UUID id, UUID surveyId, String prompt, String questionType,
                                   int position, java.util.List<String> options) { }

    public record SurveyAnswerRequest(
            @NotNull UUID surveyId,
            @NotNull UUID questionId,
            @NotBlank @Size(max = 5000) String answer,
            boolean anonymous
    ) { }

    public record SurveyAnswerResponse(UUID id, UUID surveyId, UUID questionId, UUID respondentId,
                                       String answer, Instant submittedAt, boolean anonymous) { }

    public record ProgramRequest(
            @NotBlank @Size(max = 180) String title,
            @NotBlank @Size(max = 2000) String description,
            @NotBlank @Size(max = 300) String location,
            @NotNull Instant startsAt,
            @NotNull Instant endsAt
    ) { }

    public record ProgramResponse(UUID id, String title, String description, String location,
                                  Instant startsAt, Instant endsAt) { }

    public record CreateRegistrationRequest(@NotNull UUID programId) { }

    public record UpdateRegistrationRequest(
            @NotNull UUID programId,
            @NotNull UUID userId,
            @NotBlank @Pattern(regexp = "REGISTERED|CANCELLED") String status
    ) { }

    public record RegistrationResponse(UUID id, UUID programId, String programTitle, UUID userId,
                                       String userName, String status, Instant registeredAt) { }

    public record AttendanceRequest(@NotNull UUID registrationId, boolean attended) { }

    public record AttendanceResponse(UUID id, UUID registrationId, boolean attended,
                                     Instant markedAt) { }

    public record FeedbackRequest(
            @NotNull UUID programId,
            @NotNull @Min(1) @Max(5) Short rating,
            @Size(max = 2000) String comments
    ) { }

    public record FeedbackResponse(UUID id, UUID programId, UUID userId, short rating,
                                   String comments, Instant submittedAt) { }

    public record SavedResourceRequest(@NotNull UUID resourceId) { }

    public record SavedResourceResponse(UUID id, UUID userId, UUID resourceId, String resourceTitle,
                                        Instant savedAt) { }

    public record LearningProgressRequest(@NotNull UUID resourceId) { }

    public record LearningProgressResponse(UUID resourceId, String resourceTitle,
                                           Instant completedAt) { }

    public record PageResponse<T>(java.util.List<T> content, int page, int size,
                                  long totalElements, int totalPages, boolean first,
                                  boolean last) { }
}
