package com.sahaya.service.impl;

import com.sahaya.dto.ApiDtos;
import com.sahaya.entity.User;
import com.sahaya.exception.ConflictException;
import com.sahaya.exception.ResourceNotFoundException;
import com.sahaya.mapper.ApiMapper;
import com.sahaya.repository.UserRepository;
import com.sahaya.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {
    private final UserRepository users;

    public UserServiceImpl(UserRepository users) {
        this.users = users;
    }

    @Override
    public Page<ApiDtos.UserResponse> list(Pageable pageable) {
        return users.findAll(pageable).map(ApiMapper::toDto);
    }

    @Override
    public ApiDtos.UserResponse get(UUID id) {
        return ApiMapper.toDto(findUser(id));
    }

    @Override
    @Transactional
    public ApiDtos.UserResponse create(ApiDtos.UserRequest request) {
        String email = normalizeEmail(request.email());
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("A user with this email already exists");
        }
        User user = new User(request.fullName().trim(), email, request.role());
        user.update(request.fullName().trim(), email, request.role(),
                request.active() == null || request.active());
        return ApiMapper.toDto(users.save(user));
    }

    @Override
    @Transactional
    public ApiDtos.UserResponse update(UUID id, ApiDtos.UserRequest request) {
        User user = findUser(id);
        String email = normalizeEmail(request.email());
        if (users.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("A user with this email already exists");
        }
        user.update(request.fullName().trim(), email, request.role(),
                request.active() == null ? user.isActive() : request.active());
        return ApiMapper.toDto(users.save(user));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        users.delete(findUser(id));
    }

    private User findUser(UUID id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
