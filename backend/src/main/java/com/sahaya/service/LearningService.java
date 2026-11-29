package com.sahaya.service;

import com.sahaya.dto.ApiDtos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface LearningService {
    Page<ApiDtos.CategoryResponse> categories(Pageable pageable);
    ApiDtos.CategoryResponse category(UUID id);
    ApiDtos.CategoryResponse createCategory(ApiDtos.CategoryRequest request);
    ApiDtos.CategoryResponse updateCategory(UUID id, ApiDtos.CategoryRequest request);
    void deleteCategory(UUID id);
    Page<ApiDtos.ResourceResponse> resources(Pageable pageable, boolean administrator);
    ApiDtos.ResourceResponse resource(UUID id, boolean administrator);
    ApiDtos.ResourceResponse createResource(ApiDtos.ResourceRequest request);
    ApiDtos.ResourceResponse updateResource(UUID id, ApiDtos.ResourceRequest request);
    void deleteResource(UUID id);
    Page<ApiDtos.SchemeResponse> schemes(Pageable pageable, boolean administrator);
    ApiDtos.SchemeResponse scheme(UUID id, boolean administrator);
    ApiDtos.SchemeResponse createScheme(ApiDtos.SchemeRequest request);
    ApiDtos.SchemeResponse updateScheme(UUID id, ApiDtos.SchemeRequest request);
    void deleteScheme(UUID id);
}
