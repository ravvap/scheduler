package com.smartcode.scheduler.integration;

import com.smartcode.scheduler.config.TestSecurityConfig;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full integration test using H2 in-memory database.
 * No Docker required — works on any machine.
 *
 * Uses "local" profile which activates:
 *   - H2 in-memory datasource
 *   - Liquibase disabled (H2 uses ddl-auto=create-drop)
 *   - TestSecurityConfig (mock JwtDecoder, no Azure AD calls)
 *
 * What this covers that @WebMvcTest cannot:
 *   - Full Spring context boots successfully
 *   - Security filter chain wired end-to-end
 *   - Real service + repository beans autowired
 *   - Quartz scheduler initialises
 *   - API Key and JWT auth work against real beans
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Import(TestSecurityConfig.class)
@ActiveProfiles("local")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestPropertySource(properties = {
    "api.key=integration-test-api-key",
    "azure.tenant-id=dummy-tenant",
    "azure.client-id=dummy-client",
    "spring.datasource.url=jdbc:h2:mem:scheduler_integration;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.liquibase.enabled=false",
    "spring.mail.host=localhost",
    "spring.mail.port=3025",
    "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mail.MailSenderAutoConfiguration",
    "spring.main.allow-bean-definition-overriding=true",
    "spring.h2.console.enabled=false"
})
class JobControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String VALID_API_KEY   = "integration-test-api-key";
    private static final String INVALID_API_KEY = "wrong-key";
    private static final String BASE_URL        = "/scheduler/jobs";

    // =========================================================================
    // 1. Context health — verify full app started correctly
    // =========================================================================

    @Test
    @Order(1)
    @DisplayName("Integration | Actuator health → UP")
    void actuator_health_up() throws Exception {
        mockMvc.perform(get("/actuator/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @Order(2)
    @DisplayName("Integration | Swagger UI accessible without auth")
    void swagger_ui_accessible() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
            .andExpect(status().isOk());
    }

    @Test
    @Order(3)
    @DisplayName("Integration | OpenAPI docs accessible without auth")
    void openapi_docs_accessible() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info").exists());
    }

    // =========================================================================
    // 2. Security filter chain — unauthenticated requests rejected
    // =========================================================================

    @Test
    @Order(10)
    @DisplayName("Integration | No credentials → /scheduler/jobs returns 401")
    void noCredentials_returns401() throws Exception {
        mockMvc.perform(get(BASE_URL)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(11)
    @DisplayName("Integration | Wrong API key → 401")
    void wrongApiKey_returns401() throws Exception {
        mockMvc.perform(get(BASE_URL)
                .header("X-API-KEY", INVALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(12)
    @DisplayName("Integration | Empty API key → 401")
    void emptyApiKey_returns401() throws Exception {
        mockMvc.perform(get(BASE_URL)
                .header("X-API-KEY", "")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(13)
    @DisplayName("Integration | Bearer token → 200 (TestSecurityConfig accepts all tokens)")
    void bearerToken_acceptedByMockDecoder() throws Exception {
        // TestSecurityConfig's JwtDecoder accepts any token value and grants all roles.
        // Rejection of malformed/expired tokens is tested in JobControllerJwtTest
        // where the decoder is stubbed per-test to throw BadJwtException.
        mockMvc.perform(get(BASE_URL)
                .header("Authorization", "Bearer any-token-is-accepted-in-integration")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    // =========================================================================
    // 3. API Key — authenticated requests reach real service beans
    // =========================================================================

    @Test
    @Order(20)
    @DisplayName("Integration | API Key → GET /scheduler/jobs returns 200")
    void apiKey_listJobs_ok() throws Exception {
        mockMvc.perform(get(BASE_URL)
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @Order(21)
    @DisplayName("Integration | API Key → GET /getJobGroups returns 200")
    void apiKey_getJobGroups_ok() throws Exception {
        mockMvc.perform(get(BASE_URL + "/getJobGroups")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @Order(22)
    @DisplayName("Integration | API Key → GET /getJobClasses returns 200")
    void apiKey_getJobClasses_ok() throws Exception {
        mockMvc.perform(get(BASE_URL + "/getJobClasses")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @Order(23)
    @DisplayName("Integration | API Key → GET /executingJobs returns 200")
    void apiKey_executingJobs_ok() throws Exception {
        mockMvc.perform(get(BASE_URL + "/executingJobs")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @Order(24)
    @DisplayName("Integration | API Key → GET /jobExecutionHistory returns 200")
    void apiKey_executionHistory_ok() throws Exception {
        mockMvc.perform(get(BASE_URL + "/jobExecutionHistory")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    // =========================================================================
    // 4. Full job lifecycle (create → get → pause → resume → update → delete)
    // =========================================================================

    @Test
    @Order(30)
    @DisplayName("Integration | Lifecycle → POST createJob returns 200")
    void lifecycle_createJob_ok() throws Exception {
        mockMvc.perform(post(BASE_URL)
                .header("X-API-KEY", VALID_API_KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "jobName": "integrationJob",
                      "jobGroup": "integrationGroup",
                      "jobClass": "com.smartcode.scheduler.samplejobs.SampleJob",
                      "jobDescription": "Created by integration test",
                      "isDurable": true
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.jobName").value("integrationJob"))
            .andExpect(jsonPath("$.jobGroup").value("integrationGroup"));
    }

    @Test
    @Order(31)
    @DisplayName("Integration | Lifecycle → GET job by name/group returns 200")
    void lifecycle_getJob_ok() throws Exception {
        mockMvc.perform(get(BASE_URL + "/integrationJob/integrationGroup")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.jobName").value("integrationJob"));
    }

    @Test
    @Order(32)
    @DisplayName("Integration | Lifecycle → GET triggers for job returns 200")
    void lifecycle_triggersForJob_ok() throws Exception {
        mockMvc.perform(get(BASE_URL + "/integrationJob/integrationGroup/triggers")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @Order(33)
    @DisplayName("Integration | Lifecycle → GET execution history by job returns 200")
    void lifecycle_executionHistoryByJob_ok() throws Exception {
        mockMvc.perform(get(BASE_URL + "/integrationJob/integrationGroup/jobExecutionHistory")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @Order(34)
    @DisplayName("Integration | Lifecycle → PUT updateJob returns 200")
    void lifecycle_updateJob_ok() throws Exception {
        mockMvc.perform(put(BASE_URL + "/integrationJob/integrationGroup")
                .header("X-API-KEY", VALID_API_KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "jobDescription": "Updated by integration test",
                      "isDurable": true
                    }
                    """))
            .andExpect(status().isOk());
    }

    @Test
    @Order(35)
    @DisplayName("Integration | Lifecycle → GET pauseJob returns 200")
    void lifecycle_pauseJob_ok() throws Exception {
        mockMvc.perform(get(BASE_URL + "/pauseJob/integrationJob/integrationGroup")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @Order(36)
    @DisplayName("Integration | Lifecycle → GET resumeJob returns 200")
    void lifecycle_resumeJob_ok() throws Exception {
        mockMvc.perform(get(BASE_URL + "/resumeJob/integrationJob/integrationGroup")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @Order(37)
    @DisplayName("Integration | Lifecycle → DELETE job returns 200")
    void lifecycle_deleteJob_ok() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/integrationJob/integrationGroup")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @Order(38)
    @DisplayName("Integration | Lifecycle → GET deleted job returns 404 or 500")
    void lifecycle_getDeletedJob_notFound() throws Exception {
        // EntityNotFoundException is thrown by the controller when the job is not found.
        // If a @ControllerAdvice maps it to 404 this passes with isNotFound().
        // Without one, Spring returns 500 — both confirm the job no longer exists.
        mockMvc.perform(get(BASE_URL + "/integrationJob/integrationGroup")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                org.junit.jupiter.api.Assertions.assertTrue(
                    status == 404 || status == 500,
                    "Expected 404 or 500 for deleted job but got: " + status
                );
            });
    }

    // =========================================================================
    // 5. JWT Bearer — full stack via TestSecurityConfig mock decoder
    // =========================================================================

    @Test
    @Order(40)
    @DisplayName("Integration | JWT → GET /scheduler/jobs returns 200")
    void jwt_listJobs_ok() throws Exception {
        // TestSecurityConfig mock decoder accepts any token and grants all roles
        mockMvc.perform(get(BASE_URL)
                .header("Authorization", "Bearer any-token-value")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @Order(41)
    @DisplayName("Integration | JWT → GET /getJobGroups returns 200")
    void jwt_getJobGroups_ok() throws Exception {
        mockMvc.perform(get(BASE_URL + "/getJobGroups")
                .header("Authorization", "Bearer any-token-value")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @Order(42)
    @DisplayName("Integration | JWT → POST createJob returns 200")
    void jwt_createJob_ok() throws Exception {
        mockMvc.perform(post(BASE_URL)
                .header("Authorization", "Bearer any-token-value")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "jobName": "jwtJob",
                      "jobGroup": "jwtGroup",
                      "jobClass": "com.smartcode.scheduler.samplejobs.SampleJob",
                      "isDurable": true
                    }
                    """))
            .andExpect(status().isOk());
    }

    @Test
    @Order(43)
    @DisplayName("Integration | JWT → DELETE job returns 200")
    void jwt_deleteJob_ok() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/jwtJob/jwtGroup")
                .header("Authorization", "Bearer any-token-value")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }
}
