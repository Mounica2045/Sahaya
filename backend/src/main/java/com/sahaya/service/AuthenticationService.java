package com.sahaya.service;

import com.sahaya.dto.AuthDtos;
import com.sahaya.security.SahayaPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

public interface AuthenticationService {
    AuthDtos.TokenResponse register(AuthDtos.RegisterRequest request);
    AuthDtos.TokenResponse login(AuthDtos.LoginRequest request);
    AuthDtos.ProfileResponse profile(UUID userId);
    AuthDtos.ProfileResponse updateProfile(UUID userId, AuthDtos.UpdateProfileRequest request);
    void changePassword(UUID userId, AuthDtos.ChangePasswordRequest request);
    void logout(Jwt jwt);
}
