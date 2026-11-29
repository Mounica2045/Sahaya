package com.sahaya.service.impl;

import com.sahaya.dto.ApiDtos;
import com.sahaya.entity.GovernmentScheme;
import com.sahaya.entity.LearningCategory;
import com.sahaya.entity.LearningResource;
import com.sahaya.exception.ConflictException;
import com.sahaya.exception.ResourceNotFoundException;
import com.sahaya.mapper.ApiMapper;
import com.sahaya.repository.GovernmentSchemeRepository;
import com.sahaya.repository.LearningCategoryRepository;
import com.sahaya.repository.LearningResourceRepository;
import com.sahaya.service.EntityLookup;
import com.sahaya.service.LearningService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class LearningServiceImpl implements LearningService {
    private final LearningCategoryRepository categories;
    private final LearningResourceRepository resources;
    private final GovernmentSchemeRepository schemes;
    private final EntityLookup lookup;

    public LearningServiceImpl(LearningCategoryRepository categories,
                               LearningResourceRepository resources,
                               GovernmentSchemeRepository schemes,
                               EntityLookup lookup) {
        this.categories = categories;
        this.resources = resources;
        this.schemes = schemes;
        this.lookup = lookup;
    }

    @Override
    public Page<ApiDtos.CategoryResponse> categories(Pageable pageable) {
        return categories.findAll(pageable).map(ApiMapper::toDto);
    }

    @Override
    public ApiDtos.CategoryResponse category(UUID id) {
        return ApiMapper.toDto(lookup.category(id));
    }

    @Override
    @Transactional
    public ApiDtos.CategoryResponse createCategory(ApiDtos.CategoryRequest request) {
        if (categories.existsBySlug(request.slug())) {
            throw new ConflictException("A learning category with this slug already exists");
        }
        return ApiMapper.toDto(categories.save(
                new LearningCategory(request.name().trim(), request.slug(), request.description())));
    }

    @Override
    @Transactional
    public ApiDtos.CategoryResponse updateCategory(UUID id, ApiDtos.CategoryRequest request) {
        LearningCategory category = lookup.category(id);
        if (categories.existsBySlugAndIdNot(request.slug(), id)) {
            throw new ConflictException("A learning category with this slug already exists");
        }
        category.update(request.name().trim(), request.slug(), request.description());
        return ApiMapper.toDto(categories.save(category));
    }

    @Override
    @Transactional
    public void deleteCategory(UUID id) {
        categories.delete(lookup.category(id));
    }

    @Override
    public Page<ApiDtos.ResourceResponse> resources(Pageable pageable, boolean administrator) {
        return (administrator ? resources.findAll(pageable) : resources.findAllByPublishedTrue(pageable))
                .map(ApiMapper::toDto);
    }

    @Override
    public ApiDtos.ResourceResponse resource(UUID id, boolean administrator) {
        LearningResource resource = lookup.resource(id);
        if (!administrator && !resource.isPublished()) {
            throw new ResourceNotFoundException("Learning resource", id);
        }
        return ApiMapper.toDto(resource);
    }

    @Override
    @Transactional
    public ApiDtos.ResourceResponse createResource(ApiDtos.ResourceRequest request) {
        LearningResource resource = new LearningResource(lookup.category(request.categoryId()),
                request.title().trim(), request.summary().trim(), request.contentUrl(),
                request.resourceType(), request.published());
        return ApiMapper.toDto(resources.save(resource));
    }

    @Override
    @Transactional
    public ApiDtos.ResourceResponse updateResource(UUID id, ApiDtos.ResourceRequest request) {
        LearningResource resource = lookup.resource(id);
        resource.update(lookup.category(request.categoryId()), request.title().trim(),
                request.summary().trim(), request.contentUrl(), request.resourceType(),
                request.published());
        return ApiMapper.toDto(resources.save(resource));
    }

    @Override
    @Transactional
    public void deleteResource(UUID id) {
        resources.delete(lookup.resource(id));
    }

    @Override
    public Page<ApiDtos.SchemeResponse> schemes(Pageable pageable, boolean administrator) {
        return (administrator ? schemes.findAll(pageable) : schemes.findAllByActiveTrue(pageable))
                .map(ApiMapper::toDto);
    }

    @Override
    public ApiDtos.SchemeResponse scheme(UUID id, boolean administrator) {
        GovernmentScheme scheme = (administrator ? schemes.findById(id) : schemes.findByIdAndActiveTrue(id))
                .orElseThrow(() -> new ResourceNotFoundException("Government scheme", id));
        return ApiMapper.toDto(scheme);
    }

    @Override
    @Transactional
    public ApiDtos.SchemeResponse createScheme(ApiDtos.SchemeRequest request) {
        return ApiMapper.toDto(schemes.save(new GovernmentScheme(request.name().trim(),
                request.summary().trim(), request.eligibility(), request.category(), request.benefits(),
                request.requiredDocuments(), request.applicationUrl(),
                request.active() == null || request.active())));
    }

    @Override
    @Transactional
    public ApiDtos.SchemeResponse updateScheme(UUID id, ApiDtos.SchemeRequest request) {
        GovernmentScheme scheme = schemes.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Government scheme", id));
        scheme.update(request.name().trim(), request.summary().trim(), request.eligibility(),
                request.category(), request.benefits(), request.requiredDocuments(),
                request.applicationUrl(), request.active() == null ? scheme.isActive() : request.active());
        return ApiMapper.toDto(schemes.save(scheme));
    }

    @Override
    @Transactional
    public void deleteScheme(UUID id) {
        schemes.delete(schemes.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Government scheme", id)));
    }
}
