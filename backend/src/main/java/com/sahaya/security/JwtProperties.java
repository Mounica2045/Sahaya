package com.sahaya.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(String secretBase64, String issuer, Duration accessTokenTtl) {
}
