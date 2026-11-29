package com.sahaya.security;

import com.sahaya.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public final class SahayaPrincipal implements UserDetails {
    private final UUID id;
    private final String fullName;
    private final String email;
    private final String passwordHash;
    private final String role;
    private final boolean active;
    private final int tokenVersion;

    public SahayaPrincipal(User user) {
        this.id = user.getId();
        this.fullName = user.getFullName();
        this.email = user.getEmail();
        this.passwordHash = user.getPasswordHash();
        this.role = user.getRole();
        this.active = user.isActive();
        this.tokenVersion = user.getTokenVersion();
    }

    public UUID id() { return id; }
    public String fullName() { return fullName; }
    public String role() { return role; }
    public int tokenVersion() { return tokenVersion; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return passwordHash == null ? "" : passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return active && passwordHash != null;
    }
}
