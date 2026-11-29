package com.sahaya.service.impl;

import com.sahaya.dto.ApiDtos;
import com.sahaya.entity.Attendance;
import com.sahaya.entity.Feedback;
import com.sahaya.entity.SavedResource;
import com.sahaya.exception.ConflictException;
import com.sahaya.exception.ResourceNotFoundException;
import com.sahaya.mapper.ApiMapper;
import com.sahaya.repository.AttendanceRepository;
import com.sahaya.repository.FeedbackRepository;
import com.sahaya.repository.SavedResourceRepository;
import com.sahaya.service.EngagementService;
import com.sahaya.service.EntityLookup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class EngagementServiceImpl implements EngagementService {
    private final AttendanceRepository attendance;
    private final FeedbackRepository feedback;
    private final SavedResourceRepository savedResources;
    private final EntityLookup lookup;

    public EngagementServiceImpl(AttendanceRepository attendance, FeedbackRepository feedback,
                                 SavedResourceRepository savedResources, EntityLookup lookup) {
        this.attendance = attendance;
        this.feedback = feedback;
        this.savedResources = savedResources;
        this.lookup = lookup;
    }

    @Override
    public Page<ApiDtos.AttendanceResponse> attendance(Pageable pageable) {
        return attendance.findAll(pageable).map(ApiMapper::toDto);
    }

    @Override
    public ApiDtos.AttendanceResponse attendance(UUID id) {
        return ApiMapper.toDto(attendance.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record", id)));
    }

    @Override
    @Transactional
    public ApiDtos.AttendanceResponse createAttendance(ApiDtos.AttendanceRequest request) {
        if (attendance.existsByRegistration_Id(request.registrationId())) {
            throw new ConflictException("Attendance has already been recorded for this registration");
        }
        return ApiMapper.toDto(attendance.save(
                new Attendance(lookup.registration(request.registrationId()), request.attended())));
    }

    @Override
    @Transactional
    public ApiDtos.AttendanceResponse updateAttendance(UUID id, ApiDtos.AttendanceRequest request) {
        Attendance record = attendance.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record", id));
        if (attendance.existsByRegistration_IdAndIdNot(request.registrationId(), id)) {
            throw new ConflictException("Attendance has already been recorded for this registration");
        }
        record.update(lookup.registration(request.registrationId()), request.attended());
        return ApiMapper.toDto(attendance.save(record));
    }

    @Override
    @Transactional
    public void deleteAttendance(UUID id) {
        attendance.delete(attendance.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record", id)));
    }

    @Override
    public Page<ApiDtos.FeedbackResponse> feedback(Pageable pageable) {
        return feedback.findAll(pageable).map(ApiMapper::toDto);
    }

    @Override
    public ApiDtos.FeedbackResponse feedback(UUID id) {
        return ApiMapper.toDto(feedback.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback", id)));
    }

    @Override
    @Transactional
    public ApiDtos.FeedbackResponse createFeedback(ApiDtos.FeedbackRequest request, UUID actorId) {
        if (feedback.existsByProgram_IdAndUser_Id(request.programId(), actorId)) {
            throw new ConflictException("This user has already submitted feedback for the program");
        }
        Feedback value = new Feedback(lookup.program(request.programId()), lookup.user(actorId),
                request.rating(), request.comments());
        return ApiMapper.toDto(feedback.save(value));
    }

    @Override
    @Transactional
    public ApiDtos.FeedbackResponse updateFeedback(UUID id, ApiDtos.FeedbackRequest request,
                                                    UUID actorId, boolean administrator) {
        Feedback value = feedback.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback", id));
        requireOwnerOrAdmin(value.getUser().getId(), value.getId(), actorId, administrator, "Feedback");
        if (feedback.existsByProgram_IdAndUser_IdAndIdNot(
                request.programId(), actorId, id)) {
            throw new ConflictException("This user has already submitted feedback for the program");
        }
        value.update(lookup.program(request.programId()), lookup.user(actorId),
                request.rating(), request.comments());
        return ApiMapper.toDto(feedback.save(value));
    }

    @Override
    @Transactional
    public void deleteFeedback(UUID id, UUID actorId, boolean administrator) {
        Feedback value = feedback.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback", id));
        requireOwnerOrAdmin(value.getUser().getId(), value.getId(), actorId, administrator, "Feedback");
        feedback.delete(value);
    }

    @Override
    public Page<ApiDtos.SavedResourceResponse> savedResources(UUID userId, UUID actorId,
                                                               boolean administrator, Pageable pageable) {
        if (administrator && userId == null) {
            return savedResources.findAll(pageable).map(ApiMapper::toDto);
        }
        UUID effectiveUserId = administrator && userId != null ? userId : actorId;
        if (administrator && userId != null) {
            lookup.user(userId);
        }
        return savedResources.findAllByUser_Id(effectiveUserId, pageable).map(ApiMapper::toDto);
    }

    @Override
    public ApiDtos.SavedResourceResponse savedResource(UUID id, UUID actorId, boolean administrator) {
        SavedResource saved = savedResources.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Saved resource", id));
        requireOwnerOrAdmin(saved.getUser().getId(), saved.getId(), actorId, administrator, "Saved resource");
        return ApiMapper.toDto(saved);
    }

    @Override
    @Transactional
    public ApiDtos.SavedResourceResponse saveResource(ApiDtos.SavedResourceRequest request, UUID actorId) {
        if (savedResources.existsByUser_IdAndResource_Id(actorId, request.resourceId())) {
            throw new ConflictException("This resource has already been saved by the user");
        }
        SavedResource saved = new SavedResource(lookup.user(actorId),
                lookup.resource(request.resourceId()));
        return ApiMapper.toDto(savedResources.save(saved));
    }

    @Override
    @Transactional
    public void deleteSavedResource(UUID id, UUID actorId, boolean administrator) {
        SavedResource saved = savedResources.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Saved resource", id));
        requireOwnerOrAdmin(saved.getUser().getId(), saved.getId(), actorId, administrator, "Saved resource");
        savedResources.delete(saved);
    }

    private void requireOwnerOrAdmin(UUID ownerId, UUID resourceId, UUID actorId,
                                     boolean administrator, String resourceName) {
        if (!administrator && !ownerId.equals(actorId)) {
            throw new ResourceNotFoundException(resourceName, resourceId);
        }
    }
}
