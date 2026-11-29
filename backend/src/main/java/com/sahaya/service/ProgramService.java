package com.sahaya.service;

import com.sahaya.dto.ApiDtos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ProgramService {
    Page<ApiDtos.ProgramResponse> programs(Pageable pageable);
    ApiDtos.ProgramResponse program(UUID id);
    ApiDtos.ProgramResponse createProgram(ApiDtos.ProgramRequest request);
    ApiDtos.ProgramResponse updateProgram(UUID id, ApiDtos.ProgramRequest request);
    void deleteProgram(UUID id);
    Page<ApiDtos.RegistrationResponse> registrations(UUID userId, boolean canViewAll, Pageable pageable);
    ApiDtos.RegistrationResponse registration(UUID id, UUID userId, boolean canViewAll);
    ApiDtos.RegistrationResponse register(ApiDtos.CreateRegistrationRequest request, UUID userId);
    ApiDtos.RegistrationResponse updateRegistration(UUID id, ApiDtos.UpdateRegistrationRequest request);
    void deleteRegistration(UUID id, UUID userId, boolean administrator);
}
