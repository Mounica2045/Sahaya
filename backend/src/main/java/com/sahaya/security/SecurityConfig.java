package com.sahaya.security;

import com.sahaya.repository.RevokedTokenRepository;
import com.sahaya.repository.UserRepository;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.scheduling.annotation.EnableScheduling;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Configuration
@EnableMethodSecurity
@EnableScheduling
@EnableConfigurationProperties({JwtProperties.class, CorsProperties.class})
public class SecurityConfig {
    @Bean
    SecretKey jwtSecretKey(JwtProperties properties) {
        try {
            byte[] key = Base64.getDecoder().decode(properties.secretBase64());
            if (key.length < 32) {
                throw new IllegalStateException("JWT_SECRET_BASE64 must decode to at least 32 bytes");
            }
            return new SecretKeySpec(key, "HmacSHA256");
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("JWT_SECRET_BASE64 must be valid Base64", exception);
        }
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey secretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey secretKey, JwtProperties properties,
                          UserRepository users, RevokedTokenRepository revokedTokens) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        OAuth2TokenValidator<Jwt> tokenClaims = jwt -> {
            try {
                String rawUserId = jwt.getClaimAsString("uid");
                String rawTokenId = jwt.getId();
                Object rawTokenVersion = jwt.getClaim("ver");
                if (rawUserId == null || rawTokenId == null || !(rawTokenVersion instanceof Number)) {
                    return invalidToken();
                }
                Number tokenVersion = (Number) rawTokenVersion;
                if (tokenVersion.doubleValue() != tokenVersion.intValue()) {
                    return invalidToken();
                }
                UUID userId = UUID.fromString(rawUserId);
                UUID tokenId = UUID.fromString(rawTokenId);
                boolean activeAccount = users.findById(userId)
                        .filter(user -> user.isActive()
                                && user.getEmail().equalsIgnoreCase(jwt.getSubject())
                                && user.getTokenVersion() == tokenVersion.intValue())
                        .isPresent();
                boolean revoked = revokedTokens.existsByTokenIdAndExpiresAtAfter(tokenId, Instant.now());
                return activeAccount && !revoked ? OAuth2TokenValidatorResult.success() : invalidToken();
            } catch (IllegalArgumentException exception) {
                return invalidToken();
            }
        };
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(properties.issuer()), tokenClaims));
        return decoder;
    }

    private OAuth2TokenValidatorResult invalidToken() {
        return OAuth2TokenValidatorResult.failure(
                new OAuth2Error("invalid_token", "The access token is invalid or revoked", null));
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(CorsProperties properties) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(properties.allowedOrigins());
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        cors.setExposedHeaders(List.of("Location"));
        cors.setAllowCredentials(false);
        cors.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cors);
        return source;
    }

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http,
                                    JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers.frameOptions(frame -> frame.deny()))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/health", "/actuator/health/**", "/livez", "/readyz", "/error")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                        .requestMatchers("/api/auth/**").authenticated()
                        .requestMatchers("/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/surveys/*/responses").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/surveys/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/survey-responses").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/survey-responses/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/survey-responses/**").hasRole("ADMIN")
                        .requestMatchers("/api/surveys/**").hasRole("ADMIN")
                        .requestMatchers("/api/learning-progress/**")
                        .hasAnyRole("ADMIN", "COMMUNITY_MEMBER", "VOLUNTEER")
                        .requestMatchers(HttpMethod.GET,
                                "/api/learning-categories/**",
                                "/api/learning-resources/**",
                                "/api/government-schemes/**",
                                "/api/community-programs/**").permitAll()
                        .requestMatchers("/api/learning-categories/**",
                                "/api/learning-resources/**",
                                "/api/government-schemes/**",
                                "/api/community-programs/**").hasRole("ADMIN")
                        .requestMatchers("/api/attendance/**").hasAnyRole("ADMIN", "VOLUNTEER")
                        .requestMatchers(HttpMethod.GET, "/api/feedback/**").hasRole("ADMIN")
                        .requestMatchers("/api/feedback/**")
                        .hasAnyRole("ADMIN", "COMMUNITY_MEMBER", "VOLUNTEER")
                        .requestMatchers(HttpMethod.PUT, "/api/program-registrations/**").hasRole("ADMIN")
                        .requestMatchers("/api/program-registrations/**")
                        .hasAnyRole("ADMIN", "COMMUNITY_MEMBER", "VOLUNTEER")
                        .requestMatchers("/api/saved-resources/**")
                        .hasAnyRole("ADMIN", "COMMUNITY_MEMBER", "VOLUNTEER")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)));
        return http.build();
    }

}
