package com.sahaya.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class JwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    private final SahayaUserDetailsService userDetails;

    public JwtAuthenticationConverter(SahayaUserDetailsService userDetails) {
        this.userDetails = userDetails;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        try {
            SahayaPrincipal principal = userDetails.loadById(UUID.fromString(jwt.getClaimAsString("uid")));
            Object tokenVersion = jwt.getClaim("ver");
            if (!principal.isEnabled() || !principal.getUsername().equalsIgnoreCase(jwt.getSubject())
                    || !(tokenVersion instanceof Number version)
                    || version.doubleValue() != version.intValue()
                    || principal.tokenVersion() != version.intValue()) {
                throw new BadCredentialsException("Invalid access token");
            }
            return new SahayaJwtAuthenticationToken(jwt, principal);
        } catch (IllegalArgumentException exception) {
            throw new BadCredentialsException("Invalid access token", exception);
        }
    }
}
