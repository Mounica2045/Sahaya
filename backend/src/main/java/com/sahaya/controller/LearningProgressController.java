package com.sahaya.controller;

import com.sahaya.dto.ApiDtos;
import com.sahaya.security.SahayaPrincipal;
import com.sahaya.service.LearningProgressService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/learning-progress")
public class LearningProgressController {
    private final LearningProgressService progress;

    public LearningProgressController(LearningProgressService progress) {
        this.progress = progress;
    }

    @GetMapping
    public List<ApiDtos.LearningProgressResponse> list(
            @AuthenticationPrincipal SahayaPrincipal principal) {
        return progress.list(principal.id());
    }

    @PostMapping
    public ResponseEntity<ApiDtos.LearningProgressResponse> complete(
            @AuthenticationPrincipal SahayaPrincipal principal,
            @Valid @RequestBody ApiDtos.LearningProgressRequest request) {
        return ResponseEntity.ok(progress.complete(principal.id(), request.resourceId()));
    }
}
