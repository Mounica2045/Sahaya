package com.sahaya.security;

import com.sahaya.dto.AuthDtos;
import com.sahaya.entity.User;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class JwtTokenService {
    private final JwtEncoder encoder;
    private final JwtProperties properties;

    public JwtTokenService(JwtEncoder encoder, JwtProperties properties) {
        this.encoder = encoder;
        this.properties = properties;
    }

    public AuthDtos.TokenResponse issue(User user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(properties.accessTokenTtl());
        UUID tokenId = UUID.randomUUID();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(user.getEmail())
                .id(tokenId.toString())
                .claim("uid", user.getId().toString())
                .claim("ver", user.getTokenVersion())
                .build();

        String encodedToken = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new AuthDtos.TokenResponse(encodedToken, "Bearer",
                properties.accessTokenTtl().toSeconds(),
                new AuthDtos.ProfileResponse(user.getId(), user.getFullName(), user.getEmail(),
                        user.getRole(), user.getCreatedAt()));
    }
}
