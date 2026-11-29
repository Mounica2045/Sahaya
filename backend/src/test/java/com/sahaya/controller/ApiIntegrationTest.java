package com.sahaya.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sahaya.entity.User;
import com.sahaya.repository.UserRepository;
import com.sahaya.security.JwtTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ApiIntegrationTest {
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository users;

    @Autowired
    private JwtTokenService tokens;

    @BeforeEach
    void authenticateAsAdministrator() {
        User administrator = users.saveAndFlush(new User("Test Administrator",
                "test-admin@example.org", "ADMIN", "$2a$12$4O4mY9T8q8mK5wV1Y2d3M.3tY8is5GzN6eAq1scGdXxQWvR7kPj7C"));
        String jwt = tokens.issue(administrator).accessToken();
        mockMvc = webAppContextSetup(context)
                .defaultRequest(get("/").header("Authorization", "Bearer " + jwt))
                .apply(springSecurity())
                .build();
    }

    @Test
    void healthEndpointReportsDatabaseReadiness() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.database").value("UP"));
    }

    @Test
    void categoryAndResourceEndpointsUseValidatedDtosAndPagination() throws Exception {
        String categoryJson = mockMvc.perform(post("/api/learning-categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Financial Literacy Practice","slug":"financial-literacy-practice",
                                 "description":"Practical money skills"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Financial Literacy Practice"))
                .andReturn().getResponse().getContentAsString();
        JsonNode category = objectMapper.readTree(categoryJson);

        mockMvc.perform(post("/api/learning-resources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":"%s","title":"A guide to budgeting",
                                 "summary":"Start with everyday money choices",
                                 "contentUrl":"https://example.org/budget",
                                 "resourceType":"GUIDE","published":true}
                                """.formatted(category.get("id").asText())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryName").value("Financial Literacy Practice"))
                .andExpect(jsonPath("$.category").doesNotExist());

        String resourceJson = mockMvc.perform(post("/api/learning-resources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":"%s","title":"CRUD guide",
                                 "summary":"Initial summary",
                                 "contentUrl":"https://example.org/crud",
                                 "resourceType":"GUIDE","published":true}
                                """.formatted(category.get("id").asText())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String resourceId = objectMapper.readTree(resourceJson).get("id").asText();

        mockMvc.perform(get("/api/learning-resources").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        mockMvc.perform(get("/api/learning-resources/" + resourceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary").value("Initial summary"));

        mockMvc.perform(put("/api/learning-resources/" + resourceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":"%s","title":"CRUD guide",
                                 "summary":"Updated summary",
                                 "contentUrl":"https://example.org/crud",
                                 "resourceType":"GUIDE","published":true}
                                """.formatted(category.get("id").asText())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary").value("Updated summary"));

        mockMvc.perform(delete("/api/learning-resources/" + resourceId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/learning-resources/" + resourceId))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidRequestsReturnFieldErrorsAndMissingResourcesReturnNotFound() throws Exception {
        mockMvc.perform(post("/api/learning-categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","slug":"Not A Slug","description":"invalid"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.slug").exists());

        mockMvc.perform(get("/api/learning-categories/00000000-0000-0000-0000-000000000001"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(
                        "Learning category with id '00000000-0000-0000-0000-000000000001' was not found"));
    }

    @Test
    void surveyResponsesRequirePublishedSurveyAndMatchingQuestion() throws Exception {
        String surveyJson = mockMvc.perform(post("/api/surveys")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Community learning needs","description":"A short survey",
                                 "status":"PUBLISHED"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String surveyId = objectMapper.readTree(surveyJson).get("id").asText();

        String questionJson = mockMvc.perform(post("/api/surveys/" + surveyId + "/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"prompt":"Which topic would you like to explore?",
                                 "questionType":"TEXT","position":1}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String questionId = objectMapper.readTree(questionJson).get("id").asText();

        mockMvc.perform(post("/api/survey-responses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"surveyId":"%s","questionId":"%s","answer":"Digital skills"}
                                """.formatted(surveyId, questionId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.answer").value("Digital skills"));
    }

    @Test
    void programDateConstraintReturnsConflict() throws Exception {
        mockMvc.perform(post("/api/community-programs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Community workshop","description":"A local workshop",
                                 "location":"Community hall",
                                 "startsAt":"2026-12-10T12:00:00Z",
                                 "endsAt":"2026-12-10T11:00:00Z"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Program end time must be on or after its start time"));
    }

    @Test
    void schemeDetailsLearningProgressAndAnonymousSurveyAnswersPersist() throws Exception {
        String schemeJson = mockMvc.perform(post("/api/government-schemes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Learning support","summary":"Support for education",
                                 "eligibility":"See official criteria","category":"Education",
                                 "benefits":"Course fee support","requiredDocuments":"Identity proof\\nApplication form",
                                 "applicationUrl":"https://example.org/apply","active":true}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.category").value("Education"))
                .andExpect(jsonPath("$.benefits").value("Course fee support"))
                .andExpect(jsonPath("$.requiredDocuments").value("Identity proof\nApplication form"))
                .andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertNotNull(objectMapper.readTree(schemeJson).get("id"));

        String categoryJson = mockMvc.perform(post("/api/learning-categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Financial Literacy Progress","slug":"financial-literacy-progress"}
                                """))
                .andReturn().getResponse().getContentAsString();
        String resourceJson = mockMvc.perform(post("/api/learning-resources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":"%s","title":"Budgeting basics","summary":"A practical guide",
                                 "resourceType":"GUIDE","published":true}
                                """.formatted(objectMapper.readTree(categoryJson).get("id").asText())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String resourceId = objectMapper.readTree(resourceJson).get("id").asText();

        mockMvc.perform(post("/api/learning-progress")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"resourceId":"%s"}
                                """.formatted(resourceId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resourceTitle").value("Budgeting basics"));
        mockMvc.perform(get("/api/learning-progress"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].resourceId").value(resourceId));

        String surveyJson = mockMvc.perform(post("/api/surveys")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Community priorities","description":"Choose a topic","status":"PUBLISHED"}
                                """))
                .andReturn().getResponse().getContentAsString();
        String surveyId = objectMapper.readTree(surveyJson).get("id").asText();
        String questionJson = mockMvc.perform(post("/api/surveys/" + surveyId + "/questions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"prompt":"Which topic matters most?","questionType":"MULTIPLE_CHOICE",
                                 "position":1,"options":["Safety","Learning"]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.options[0]").value("Safety"))
                .andReturn().getResponse().getContentAsString();
        String questionId = objectMapper.readTree(questionJson).get("id").asText();

        mockMvc.perform(post("/api/survey-responses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"surveyId":"%s","questionId":"%s","answer":"Safety","anonymous":true}
                                """.formatted(surveyId, questionId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.anonymous").value(true))
                .andExpect(jsonPath("$.respondentId").doesNotExist());

        mockMvc.perform(post("/api/survey-responses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"surveyId":"%s","questionId":"%s","answer":"Unlisted","anonymous":true}
                                """.formatted(surveyId, questionId)))
                .andExpect(status().isConflict());
    }

    @Test
    void userRegistrationAttendanceFeedbackAndSavedResourceKeepTheirRelationships() throws Exception {
        String userJson = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Asha Rao","email":"ASHA@example.org","role":"COMMUNITY_MEMBER"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.email").value("asha@example.org"))
                .andReturn().getResponse().getContentAsString();
        String userId = objectMapper.readTree(userJson).get("id").asText();

        String categoryJson = mockMvc.perform(post("/api/learning-categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Community Learning","slug":"community-learning"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String categoryId = objectMapper.readTree(categoryJson).get("id").asText();

        String resourceJson = mockMvc.perform(post("/api/learning-resources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryId":"%s","title":"A learning guide","summary":"A practical guide",
                                 "resourceType":"GUIDE","published":true}
                                """.formatted(categoryId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String resourceId = objectMapper.readTree(resourceJson).get("id").asText();

        String programJson = mockMvc.perform(post("/api/community-programs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Community session","description":"An in-person learning session",
                                 "location":"Community hall","startsAt":"2026-12-10T10:00:00Z",
                                 "endsAt":"2026-12-10T12:00:00Z"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String programId = objectMapper.readTree(programJson).get("id").asText();

        String registrationJson = mockMvc.perform(post("/api/program-registrations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"programId":"%s"}
                                """.formatted(programId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.programTitle").value("Community session"))
                .andExpect(jsonPath("$.userName").value("Test Administrator"))
                .andReturn().getResponse().getContentAsString();
        String registrationId = objectMapper.readTree(registrationJson).get("id").asText();

        mockMvc.perform(post("/api/program-registrations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"programId":"%s"}
                                """.formatted(programId)))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/attendance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"registrationId":"%s","attended":true}
                                """.formatted(registrationId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.attended").value(true));

        mockMvc.perform(post("/api/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"programId":"%s","rating":5,
                                 "comments":"Helpful session"}
                                """.formatted(programId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));

        mockMvc.perform(post("/api/saved-resources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"resourceId":"%s"}
                                """.formatted(resourceId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.resourceTitle").value("A learning guide"));
    }
}
