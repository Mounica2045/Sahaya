package com.sahaya.controller;

import com.sahaya.dto.ApiDtos;
import com.sahaya.mapper.ApiMapper;
import com.sahaya.service.ProgramService;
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
public class ProgramController {
    private final ProgramService programs;

    public ProgramController(ProgramService programs) {
        this.programs = programs;
    }

    @GetMapping("/community-programs")
    public ApiDtos.PageResponse<ApiDtos.ProgramResponse> listPrograms(
            @PageableDefault(size = 20, sort = "startsAt") Pageable pageable) {
        return ApiMapper.toPage(programs.programs(pageable), value -> value);
    }

    @GetMapping("/community-programs/{programId}")
    public ApiDtos.ProgramResponse getProgram(@PathVariable UUID programId) {
        return programs.program(programId);
    }

    @PostMapping("/community-programs")
    public ResponseEntity<ApiDtos.ProgramResponse> createProgram(
            @Valid @RequestBody ApiDtos.ProgramRequest request) {
        ApiDtos.ProgramResponse created = programs.createProgram(request);
        return created("/api/community-programs/", created.id(), created);
    }

    @PutMapping("/community-programs/{programId}")
    public ApiDtos.ProgramResponse updateProgram(@PathVariable UUID programId,
            @Valid @RequestBody ApiDtos.ProgramRequest request) {
        return programs.updateProgram(programId, request);
    }

    @DeleteMapping("/community-programs/{programId}")
    public ResponseEntity<Void> deleteProgram(@PathVariable UUID programId) {
        programs.deleteProgram(programId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/program-registrations")
    public ApiDtos.PageResponse<ApiDtos.RegistrationResponse> listRegistrations(
            @AuthenticationPrincipal SahayaPrincipal principal,
            @PageableDefault(size = 20, sort = "registeredAt") Pageable pageable) {
        boolean canViewAll = principal.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_VOLUNTEER"));
        return ApiMapper.toPage(programs.registrations(principal.id(), canViewAll, pageable),
                value -> value);
    }

    @GetMapping("/program-registrations/{registrationId}")
    public ApiDtos.RegistrationResponse getRegistration(@PathVariable UUID registrationId,
            @AuthenticationPrincipal SahayaPrincipal principal) {
        boolean canViewAll = principal.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_VOLUNTEER"));
        return programs.registration(registrationId, principal.id(), canViewAll);
    }

    @PostMapping("/program-registrations")
    public ResponseEntity<ApiDtos.RegistrationResponse> register(
            @AuthenticationPrincipal SahayaPrincipal principal,
            @Valid @RequestBody ApiDtos.CreateRegistrationRequest request) {
        ApiDtos.RegistrationResponse created = programs.register(request, principal.id());
        return created("/api/program-registrations/", created.id(), created);
    }

    @PutMapping("/program-registrations/{registrationId}")
    public ApiDtos.RegistrationResponse updateRegistration(@PathVariable UUID registrationId,
            @Valid @RequestBody ApiDtos.UpdateRegistrationRequest request) {
        return programs.updateRegistration(registrationId, request);
    }

    @DeleteMapping("/program-registrations/{registrationId}")
    public ResponseEntity<Void> deleteRegistration(@PathVariable UUID registrationId,
            @AuthenticationPrincipal SahayaPrincipal principal) {
        boolean administrator = principal.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        programs.deleteRegistration(registrationId, principal.id(), administrator);
        return ResponseEntity.noContent().build();
    }

    private <T> ResponseEntity<T> created(String path, UUID id, T body) {
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(path).path("{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).body(body);
    }
}
