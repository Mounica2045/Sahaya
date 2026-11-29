package com.sahaya.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sahaya.entity.User;
import com.sahaya.repository.UserRepository;
import com.sahaya.security.JwtTokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthIntegrationTest {
    private static final String PASSWORD = "Sahaya test password 123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenService tokens;

    @Test
    void registrationCreatesMemberWithHashedPasswordAndNoSecretResponseFields() throws Exception {
        String email = uniqueEmail();
        String response = register(email);

        JsonNode body = objectMapper.readTree(response);
        org.junit.jupiter.api.Assertions.assertEquals("COMMUNITY_MEMBER",
                body.path("user").path("role").asText());
        org.junit.jupiter.api.Assertions.assertFalse(body.path("user").has("passwordHash"));
        org.junit.jupiter.api.Assertions.assertFalse(body.path("user").has("password"));

        User stored = users.findByEmailIgnoreCase(email).orElseThrow();
        org.junit.jupiter.api.Assertions.assertNotEquals(PASSWORD, stored.getPasswordHash());
        org.junit.jupiter.api.Assertions.assertTrue(passwordEncoder.matches(PASSWORD, stored.getPasswordHash()));
    }

    @Test
    void loginAuthenticatesAndReturnsOnlySafeProfileData() throws Exception {
        String email = uniqueEmail();
        register(email);

        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email.toUpperCase(), PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        String accessToken = objectMapper.readTree(response).path("accessToken").asText();

        mockMvc.perform(get("/api/auth/profile").header("Authorization", bearer(accessToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("COMMUNITY_MEMBER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"wrong password"}
                                """.formatted(email)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void communityMemberCannotUseAdminEndpointAndAdministratorCan() throws Exception {
        String memberToken = accessToken(register(uniqueEmail()));
        mockMvc.perform(post("/api/learning-categories")
                        .header("Authorization", bearer(memberToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Financial Literacy Admin Test","slug":"financial-literacy-admin-test",
                                 "description":"Practical money skills"}
                                """))
                .andExpect(status().isForbidden());

        User administrator = users.saveAndFlush(new User("Test Administrator",
                uniqueEmail(), "ADMIN", passwordEncoder.encode(PASSWORD)));
        mockMvc.perform(post("/api/learning-categories")
                        .header("Authorization", bearer(tokens.issue(administrator).accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Financial Literacy Admin Test","slug":"financial-literacy-admin-test",
                                 "description":"Practical money skills"}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void logoutRevokesBearerTokenAndProtectedEndpointsRejectMissingTokens() throws Exception {
        String token = accessToken(register(uniqueEmail()));

        mockMvc.perform(get("/api/auth/profile"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/logout").header("Authorization", bearer(token)))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/auth/profile").header("Authorization", bearer(token)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changingPasswordInvalidatesExistingTokens() throws Exception {
        String email = uniqueEmail();
        String token = accessToken(register(email));

        mockMvc.perform(put("/api/auth/password")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword":"%s","newPassword":"A different password 456"}
                                """.formatted(PASSWORD)))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/auth/profile").header("Authorization", bearer(token)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"A different password 456"}
                                """.formatted(email)))
                .andExpect(status().isOk());
    }

    @Test
    void corsAllowsConfiguredFrontendOrigin() throws Exception {
        mockMvc.perform(options("/api/auth/login")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Credentials"));
    }

    private String register(String email) throws Exception {
        return mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Test Member","email":"%s","password":"%s"}
                                """.formatted(email, PASSWORD)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
    }

    private String accessToken(String response) throws Exception {
        return objectMapper.readTree(response).path("accessToken").asText();
    }

    private String uniqueEmail() {
        return "member-" + UUID.randomUUID() + "@example.org";
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
