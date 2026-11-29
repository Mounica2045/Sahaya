package com.sahaya.service.impl;

import com.sahaya.dto.ApiDtos;
import com.sahaya.entity.LearningProgress;
import com.sahaya.repository.LearningProgressRepository;
import com.sahaya.service.EntityLookup;
import com.sahaya.service.LearningProgressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class LearningProgressServiceImpl implements LearningProgressService {
    private final LearningProgressRepository progress;
    private final EntityLookup lookup;

    public LearningProgressServiceImpl(LearningProgressRepository progress, EntityLookup lookup) {
        this.progress = progress;
        this.lookup = lookup;
    }

    @Override
    public List<ApiDtos.LearningProgressResponse> list(UUID userId) {
        return progress.findAllByUser_IdOrderByCompletedAtDesc(userId).stream()
                .map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public ApiDtos.LearningProgressResponse complete(UUID userId, UUID resourceId) {
        LearningProgress item = progress.findByUser_IdAndResource_Id(userId, resourceId)
                .orElseGet(() -> progress.save(new LearningProgress(
                        lookup.user(userId), lookup.resource(resourceId))));
        return toResponse(item);
    }

    private ApiDtos.LearningProgressResponse toResponse(LearningProgress item) {
        return new ApiDtos.LearningProgressResponse(item.getResource().getId(),
                item.getResource().getTitle(), item.getCompletedAt());
    }
}
