package com.sahaya.controller;

import com.sahaya.dto.ApiDtos;
import com.sahaya.mapper.ApiMapper;
import com.sahaya.security.SahayaPrincipal;
import com.sahaya.service.LearningService;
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
public class LearningController {
    private final LearningService learning;

    public LearningController(LearningService learning) {
        this.learning = learning;
    }

    @GetMapping("/api/learning-categories")
    public ApiDtos.PageResponse<ApiDtos.CategoryResponse> categories(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ApiMapper.toPage(learning.categories(pageable), value -> value);
    }

    @GetMapping("/api/learning-categories/{id}")
    public ApiDtos.CategoryResponse category(@PathVariable UUID id) {
        return learning.category(id);
    }

    @PostMapping("/api/learning-categories")
    public ResponseEntity<ApiDtos.CategoryResponse> createCategory(
            @Valid @RequestBody ApiDtos.CategoryRequest request) {
        ApiDtos.CategoryResponse created = learning.createCategory(request);
        return created("/api/learning-categories/", created.id(), created);
    }

    @PutMapping("/api/learning-categories/{id}")
    public ApiDtos.CategoryResponse updateCategory(@PathVariable UUID id,
            @Valid @RequestBody ApiDtos.CategoryRequest request) {
        return learning.updateCategory(id, request);
    }

    @DeleteMapping("/api/learning-categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable UUID id) {
        learning.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/learning-resources")
    public ApiDtos.PageResponse<ApiDtos.ResourceResponse> resources(
            @AuthenticationPrincipal(errorOnInvalidType = false) SahayaPrincipal principal,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ApiMapper.toPage(learning.resources(pageable, isAdministrator(principal)), value -> value);
    }

    @GetMapping("/api/learning-resources/{id}")
    public ApiDtos.ResourceResponse resource(@PathVariable UUID id,
            @AuthenticationPrincipal(errorOnInvalidType = false) SahayaPrincipal principal) {
        return learning.resource(id, isAdministrator(principal));
    }

    @PostMapping("/api/learning-resources")
    public ResponseEntity<ApiDtos.ResourceResponse> createResource(
            @Valid @RequestBody ApiDtos.ResourceRequest request) {
        ApiDtos.ResourceResponse created = learning.createResource(request);
        return created("/api/learning-resources/", created.id(), created);
    }

    @PutMapping("/api/learning-resources/{id}")
    public ApiDtos.ResourceResponse updateResource(@PathVariable UUID id,
            @Valid @RequestBody ApiDtos.ResourceRequest request) {
        return learning.updateResource(id, request);
    }

    @DeleteMapping("/api/learning-resources/{id}")
    public ResponseEntity<Void> deleteResource(@PathVariable UUID id) {
        learning.deleteResource(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/government-schemes")
    public ApiDtos.PageResponse<ApiDtos.SchemeResponse> schemes(
            @AuthenticationPrincipal(errorOnInvalidType = false) SahayaPrincipal principal,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ApiMapper.toPage(learning.schemes(pageable, isAdministrator(principal)), value -> value);
    }

    @GetMapping("/api/government-schemes/{id}")
    public ApiDtos.SchemeResponse scheme(@PathVariable UUID id,
            @AuthenticationPrincipal(errorOnInvalidType = false) SahayaPrincipal principal) {
        return learning.scheme(id, isAdministrator(principal));
    }

    @PostMapping("/api/government-schemes")
    public ResponseEntity<ApiDtos.SchemeResponse> createScheme(
            @Valid @RequestBody ApiDtos.SchemeRequest request) {
        ApiDtos.SchemeResponse created = learning.createScheme(request);
        return created("/api/government-schemes/", created.id(), created);
    }

    @PutMapping("/api/government-schemes/{id}")
    public ApiDtos.SchemeResponse updateScheme(@PathVariable UUID id,
            @Valid @RequestBody ApiDtos.SchemeRequest request) {
        return learning.updateScheme(id, request);
    }

    @DeleteMapping("/api/government-schemes/{id}")
    public ResponseEntity<Void> deleteScheme(@PathVariable UUID id) {
        learning.deleteScheme(id);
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
