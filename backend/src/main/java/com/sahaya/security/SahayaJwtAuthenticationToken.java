package com.sahaya.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.authentication.AbstractAuthenticationToken;

import java.util.Collection;

public final class SahayaJwtAuthenticationToken extends AbstractAuthenticationToken {
    private final Jwt jwt;
    private final SahayaPrincipal principal;

    public SahayaJwtAuthenticationToken(Jwt jwt, SahayaPrincipal principal) {
        super(principal.getAuthorities());
        this.jwt = jwt;
        this.principal = principal;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return "";
    }

    @Override
    public SahayaPrincipal getPrincipal() {
        return principal;
    }

    public Jwt getJwt() {
        return jwt;
    }

    @Override
    public String getName() {
        return principal.getUsername();
    }
}
