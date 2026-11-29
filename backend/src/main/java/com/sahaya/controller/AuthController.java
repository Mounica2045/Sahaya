package com.sahaya.controller;

import com.sahaya.dto.AuthDtos;
import com.sahaya.security.SahayaJwtAuthenticationToken;
import com.sahaya.security.SahayaPrincipal;
import com.sahaya.service.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationService authentication;

    public AuthController(AuthenticationService authentication) {
        this.authentication = authentication;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthDtos.TokenResponse> register(
            @Valid @RequestBody AuthDtos.RegisterRequest request) {
        return ResponseEntity.status(201).body(authentication.register(request));
    }

    @PostMapping("/login")
    public AuthDtos.TokenResponse login(@Valid @RequestBody AuthDtos.LoginRequest request) {
        return authentication.login(request);
    }

    @GetMapping("/profile")
    public AuthDtos.ProfileResponse profile(@AuthenticationPrincipal SahayaPrincipal principal) {
        return authentication.profile(principal.id());
    }

    @PutMapping("/profile")
    public AuthDtos.ProfileResponse updateProfile(@AuthenticationPrincipal SahayaPrincipal principal,
            @Valid @RequestBody AuthDtos.UpdateProfileRequest request) {
        return authentication.updateProfile(principal.id(), request);
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal SahayaPrincipal principal,
            @Valid @RequestBody AuthDtos.ChangePasswordRequest request) {
        authentication.changePassword(principal.id(), request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CurrentSecurityContext(expression = "authentication")
            SahayaJwtAuthenticationToken authenticationToken) {
        Jwt jwt = authenticationToken.getJwt();
        authentication.logout(jwt);
        return ResponseEntity.noContent().build();
    }
}
