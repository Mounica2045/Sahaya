package com.sahaya.service;

import com.sahaya.dto.ApiDtos;

import java.util.List;
import java.util.UUID;

public interface LearningProgressService {
    List<ApiDtos.LearningProgressResponse> list(UUID userId);
    ApiDtos.LearningProgressResponse complete(UUID userId, UUID resourceId);
}
