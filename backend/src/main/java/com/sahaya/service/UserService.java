package com.sahaya.service;

import com.sahaya.dto.ApiDtos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserService {
    Page<ApiDtos.UserResponse> list(Pageable pageable);
    ApiDtos.UserResponse get(UUID id);
    ApiDtos.UserResponse create(ApiDtos.UserRequest request);
    ApiDtos.UserResponse update(UUID id, ApiDtos.UserRequest request);
    void delete(UUID id);
}
