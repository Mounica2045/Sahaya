package com.sahaya.service;

import com.sahaya.dto.ApiDtos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface EngagementService {
    Page<ApiDtos.AttendanceResponse> attendance(Pageable pageable);
    ApiDtos.AttendanceResponse attendance(UUID id);
    ApiDtos.AttendanceResponse createAttendance(ApiDtos.AttendanceRequest request);
    ApiDtos.AttendanceResponse updateAttendance(UUID id, ApiDtos.AttendanceRequest request);
    void deleteAttendance(UUID id);
    Page<ApiDtos.FeedbackResponse> feedback(Pageable pageable);
    ApiDtos.FeedbackResponse feedback(UUID id);
    ApiDtos.FeedbackResponse updateFeedback(UUID id, ApiDtos.FeedbackRequest request,
                                             UUID actorId, boolean administrator);
    void deleteFeedback(UUID id, UUID actorId, boolean administrator);
    Page<ApiDtos.SavedResourceResponse> savedResources(UUID userId, UUID actorId,
                                                        boolean administrator, Pageable pageable);
    ApiDtos.SavedResourceResponse savedResource(UUID id, UUID actorId, boolean administrator);
    ApiDtos.SavedResourceResponse saveResource(ApiDtos.SavedResourceRequest request, UUID actorId);
    void deleteSavedResource(UUID id, UUID actorId, boolean administrator);
    ApiDtos.FeedbackResponse createFeedback(ApiDtos.FeedbackRequest request, UUID actorId);
}
