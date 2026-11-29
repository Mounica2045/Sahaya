package com.sahaya.service.impl;

import com.sahaya.dto.AuthDtos;
import com.sahaya.entity.RevokedToken;
import com.sahaya.entity.User;
import com.sahaya.exception.ConflictException;
import com.sahaya.exception.ResourceNotFoundException;
import com.sahaya.repository.RevokedTokenRepository;
import com.sahaya.repository.UserRepository;
import com.sahaya.security.JwtTokenService;
import com.sahaya.security.SahayaPrincipal;
import com.sahaya.service.AuthenticationService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class AuthenticationServiceImpl implements AuthenticationService {
    private static final String COMMUNITY_MEMBER = "COMMUNITY_MEMBER";

    private final UserRepository users;
    private final RevokedTokenRepository revokedTokens;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService tokens;

    public AuthenticationServiceImpl(UserRepository users, RevokedTokenRepository revokedTokens,
                                     PasswordEncoder passwordEncoder,
                                     AuthenticationManager authenticationManager,
                                     JwtTokenService tokens) {
        this.users = users;
        this.revokedTokens = revokedTokens;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokens = tokens;
    }

    @Override
    @Transactional
    public AuthDtos.TokenResponse register(AuthDtos.RegisterRequest request) {
        String email = normalizeEmail(request.email());
        validateBcryptPasswordLength(request.password());
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }

        User user = new User(request.fullName().trim(), email, COMMUNITY_MEMBER,
                passwordEncoder.encode(request.password()));
        User saved = users.saveAndFlush(user);
        return tokens.issue(saved);
    }

    @Override
    public AuthDtos.TokenResponse login(AuthDtos.LoginRequest request) {
        validateBcryptPasswordLength(request.password());
        try {
            var authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            normalizeEmail(request.email()), request.password()));
            SahayaPrincipal principal = (SahayaPrincipal) authentication.getPrincipal();
            User user = users.findById(principal.id())
                    .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
            return tokens.issue(user);
        } catch (AuthenticationException exception) {
            throw new BadCredentialsException("Invalid email or password");
        }
    }

    @Override
    public AuthDtos.ProfileResponse profile(UUID userId) {
        return toProfile(findUser(userId));
    }

    @Override
    @Transactional
    public AuthDtos.ProfileResponse updateProfile(UUID userId, AuthDtos.UpdateProfileRequest request) {
        User user = findUser(userId);
        String email = normalizeEmail(request.email());
        if (users.existsByEmailIgnoreCaseAndIdNot(email, userId)) {
            throw new ConflictException("An account with this email already exists");
        }
        user.updateProfile(request.fullName().trim(), email);
        return toProfile(users.save(user));
    }

    @Override
    @Transactional
    public void changePassword(UUID userId, AuthDtos.ChangePasswordRequest request) {
        validateBcryptPasswordLength(request.currentPassword());
        validateBcryptPasswordLength(request.newPassword());
        User user = findUser(userId);
        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Current password is incorrect");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new ConflictException("New password must be different from the current password");
        }
        user.changePassword(passwordEncoder.encode(request.newPassword()));
        users.save(user);
    }

    @Override
    @Transactional
    public void logout(Jwt jwt) {
        UUID tokenId = UUID.fromString(jwt.getId());
        revokedTokens.save(new RevokedToken(tokenId, jwt.getExpiresAt()));
    }

    private User findUser(UUID id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private AuthDtos.ProfileResponse toProfile(User user) {
        return new AuthDtos.ProfileResponse(user.getId(), user.getFullName(), user.getEmail(),
                user.getRole(), user.getCreatedAt());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void validateBcryptPasswordLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadCredentialsException("Password is invalid");
        }
    }
}
