package com.sahaya.controller;

import com.sahaya.dto.ApiDtos;
import com.sahaya.mapper.ApiMapper;
import com.sahaya.service.EngagementService;
import com.sahaya.security.SahayaPrincipal;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class EngagementController {
    private final EngagementService engagement;

    public EngagementController(EngagementService engagement) {
        this.engagement = engagement;
    }

    @GetMapping("/attendance")
    public ApiDtos.PageResponse<ApiDtos.AttendanceResponse> listAttendance(
            @PageableDefault(size = 20, sort = "markedAt") Pageable pageable) {
        return ApiMapper.toPage(engagement.attendance(pageable), value -> value);
    }

    @GetMapping("/attendance/{attendanceId}")
    public ApiDtos.AttendanceResponse getAttendance(@PathVariable UUID attendanceId) {
        return engagement.attendance(attendanceId);
    }

    @PostMapping("/attendance")
    public ResponseEntity<ApiDtos.AttendanceResponse> createAttendance(
            @Valid @RequestBody ApiDtos.AttendanceRequest request) {
        ApiDtos.AttendanceResponse created = engagement.createAttendance(request);
        return created("/api/attendance/", created.id(), created);
    }

    @PutMapping("/attendance/{attendanceId}")
    public ApiDtos.AttendanceResponse updateAttendance(@PathVariable UUID attendanceId,
            @Valid @RequestBody ApiDtos.AttendanceRequest request) {
        return engagement.updateAttendance(attendanceId, request);
    }

    @DeleteMapping("/attendance/{attendanceId}")
    public ResponseEntity<Void> deleteAttendance(@PathVariable UUID attendanceId) {
        engagement.deleteAttendance(attendanceId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/feedback")
    public ApiDtos.PageResponse<ApiDtos.FeedbackResponse> listFeedback(
            @PageableDefault(size = 20, sort = "submittedAt") Pageable pageable) {
        return ApiMapper.toPage(engagement.feedback(pageable), value -> value);
    }

    @GetMapping("/feedback/{feedbackId}")
    public ApiDtos.FeedbackResponse getFeedback(@PathVariable UUID feedbackId) {
        return engagement.feedback(feedbackId);
    }

    @PostMapping("/feedback")
    public ResponseEntity<ApiDtos.FeedbackResponse> createFeedback(
            @AuthenticationPrincipal SahayaPrincipal principal,
            @Valid @RequestBody ApiDtos.FeedbackRequest request) {
        ApiDtos.FeedbackResponse created = engagement.createFeedback(request, principal.id());
        return created("/api/feedback/", created.id(), created);
    }

    @PutMapping("/feedback/{feedbackId}")
    public ApiDtos.FeedbackResponse updateFeedback(@PathVariable UUID feedbackId,
            @AuthenticationPrincipal SahayaPrincipal principal,
            @Valid @RequestBody ApiDtos.FeedbackRequest request) {
        boolean administrator = principal.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return engagement.updateFeedback(feedbackId, request, principal.id(), administrator);
    }

    @DeleteMapping("/feedback/{feedbackId}")
    public ResponseEntity<Void> deleteFeedback(@PathVariable UUID feedbackId,
            @AuthenticationPrincipal SahayaPrincipal principal) {
        boolean administrator = principal.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        engagement.deleteFeedback(feedbackId, principal.id(), administrator);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/saved-resources")
    public ApiDtos.PageResponse<ApiDtos.SavedResourceResponse> listSavedResources(
            @AuthenticationPrincipal SahayaPrincipal principal,
            @RequestParam(required = false) UUID userId,
            @PageableDefault(size = 20, sort = "savedAt") Pageable pageable) {
        boolean administrator = principal.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return ApiMapper.toPage(engagement.savedResources(userId, principal.id(), administrator, pageable),
                value -> value);
    }

    @GetMapping("/saved-resources/{savedResourceId}")
    public ApiDtos.SavedResourceResponse getSavedResource(@PathVariable UUID savedResourceId,
            @AuthenticationPrincipal SahayaPrincipal principal) {
        boolean administrator = principal.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return engagement.savedResource(savedResourceId, principal.id(), administrator);
    }

    @PostMapping("/saved-resources")
    public ResponseEntity<ApiDtos.SavedResourceResponse> saveResource(
            @AuthenticationPrincipal SahayaPrincipal principal,
            @Valid @RequestBody ApiDtos.SavedResourceRequest request) {
        ApiDtos.SavedResourceResponse created = engagement.saveResource(request, principal.id());
        return created("/api/saved-resources/", created.id(), created);
    }

    @DeleteMapping("/saved-resources/{savedResourceId}")
    public ResponseEntity<Void> deleteSavedResource(@PathVariable UUID savedResourceId,
            @AuthenticationPrincipal SahayaPrincipal principal) {
        boolean administrator = principal.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        engagement.deleteSavedResource(savedResourceId, principal.id(), administrator);
        return ResponseEntity.noContent().build();
    }

    private <T> ResponseEntity<T> created(String path, UUID id, T body) {
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(path).path("{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).body(body);
    }
}
