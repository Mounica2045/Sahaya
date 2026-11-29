package com.sahaya.service.impl;

import com.sahaya.dto.ApiDtos;
import com.sahaya.entity.CommunityProgram;
import com.sahaya.entity.ProgramRegistration;
import com.sahaya.exception.ConflictException;
import com.sahaya.exception.ResourceNotFoundException;
import com.sahaya.mapper.ApiMapper;
import com.sahaya.repository.CommunityProgramRepository;
import com.sahaya.repository.ProgramRegistrationRepository;
import com.sahaya.service.EntityLookup;
import com.sahaya.service.ProgramService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ProgramServiceImpl implements ProgramService {
    private final CommunityProgramRepository programs;
    private final ProgramRegistrationRepository registrations;
    private final EntityLookup lookup;

    public ProgramServiceImpl(CommunityProgramRepository programs,
                              ProgramRegistrationRepository registrations, EntityLookup lookup) {
        this.programs = programs;
        this.registrations = registrations;
        this.lookup = lookup;
    }

    @Override
    public Page<ApiDtos.ProgramResponse> programs(Pageable pageable) {
        return programs.findAll(pageable).map(ApiMapper::toDto);
    }

    @Override
    public ApiDtos.ProgramResponse program(UUID id) {
        return ApiMapper.toDto(lookup.program(id));
    }

    @Override
    @Transactional
    public ApiDtos.ProgramResponse createProgram(ApiDtos.ProgramRequest request) {
        validateDates(request.startsAt(), request.endsAt());
        CommunityProgram program = new CommunityProgram(request.title().trim(),
                request.description().trim(), request.location().trim(),
                request.startsAt(), request.endsAt());
        return ApiMapper.toDto(programs.save(program));
    }

    @Override
    @Transactional
    public ApiDtos.ProgramResponse updateProgram(UUID id, ApiDtos.ProgramRequest request) {
        validateDates(request.startsAt(), request.endsAt());
        CommunityProgram program = lookup.program(id);
        program.update(request.title().trim(), request.description().trim(), request.location().trim(),
                request.startsAt(), request.endsAt());
        return ApiMapper.toDto(programs.save(program));
    }

    @Override
    @Transactional
    public void deleteProgram(UUID id) {
        programs.delete(lookup.program(id));
    }

    @Override
    public Page<ApiDtos.RegistrationResponse> registrations(UUID userId, boolean canViewAll,
                                                              Pageable pageable) {
        return (canViewAll ? registrations.findAll(pageable)
                : registrations.findAllByUser_Id(userId, pageable)).map(ApiMapper::toDto);
    }

    @Override
    public ApiDtos.RegistrationResponse registration(UUID id, UUID userId, boolean canViewAll) {
        ProgramRegistration registration = findRegistration(id);
        requireOwnerOrAdmin(registration, userId, canViewAll, "Program registration");
        return ApiMapper.toDto(registration);
    }

    @Override
    @Transactional
    public ApiDtos.RegistrationResponse register(ApiDtos.CreateRegistrationRequest request, UUID userId) {
        if (registrations.existsByProgram_IdAndUser_Id(request.programId(), userId)) {
            throw new ConflictException("This user is already registered for the program");
        }
        ProgramRegistration registration = new ProgramRegistration(
                lookup.program(request.programId()), lookup.user(userId), "REGISTERED");
        return ApiMapper.toDto(registrations.save(registration));
    }

    @Override
    @Transactional
    public ApiDtos.RegistrationResponse updateRegistration(UUID id,
            ApiDtos.UpdateRegistrationRequest request) {
        ProgramRegistration registration = findRegistration(id);
        if (registrations.existsByProgram_IdAndUser_IdAndIdNot(
                request.programId(), request.userId(), id)) {
            throw new ConflictException("This user is already registered for the program");
        }
        registration.update(lookup.program(request.programId()), lookup.user(request.userId()),
                request.status());
        return ApiMapper.toDto(registrations.save(registration));
    }

    @Override
    @Transactional
    public void deleteRegistration(UUID id, UUID userId, boolean administrator) {
        ProgramRegistration registration = findRegistration(id);
        requireOwnerOrAdmin(registration, userId, administrator, "Program registration");
        registrations.delete(registration);
    }

    private void validateDates(java.time.Instant startsAt, java.time.Instant endsAt) {
        if (endsAt.isBefore(startsAt)) {
            throw new ConflictException("Program end time must be on or after its start time");
        }
    }

    private ProgramRegistration findRegistration(UUID id) {
        return registrations.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Program registration", id));
    }

    private void requireOwnerOrAdmin(ProgramRegistration registration, UUID userId,
                                     boolean administrator, String resource) {
        if (!administrator && !registration.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException(resource, registration.getId());
        }
    }
}
