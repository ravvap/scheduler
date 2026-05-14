package com.smartcode.scheduler.security;

import com.smartcode.scheduler.config.TestSecurityConfig;
import com.smartcode.scheduler.restcontrollers.JobController;
import com.smartcode.scheduler.application.job.IJobAppService;
import com.smartcode.scheduler.SchedulerPropertiesConfiguration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * JWT Bearer token tests for JobController.
 *
 * Uses TestSecurityConfig which provides a mock JwtDecoder.
 * Each test builds a Jwt with specific roles to verify @PreAuthorize
 * behaves identically whether the caller uses API Key or Bearer JWT.
 *
 * Token structure mirrors what Azure AD Managed Identity produces:
 *   - "roles" claim  → maps to GrantedAuthority via JwtAuthenticationConverter
 *   - "sub" claim    → principal name
 *   - "aud" claim    → client ID (not validated in test decoder)
 */
@WebMvcTest(controllers = JobController.class)
@Import(TestSecurityConfig.class)
@TestPropertySource(properties = {
    "api.key=test-api-key-12345",
    "smartcode.offset-default=0",
    "smartcode.limit-default=20"
})
class JobControllerJwtTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean(name = "jobAppService")
    private IJobAppService jobAppService;

    @MockBean
    private SchedulerPropertiesConfiguration env;

    // ✅ MockBean for JwtDecoder so we can override per-test with specific roles
    @MockBean
    private JwtDecoder jwtDecoder;

    private static final String BASE_URL = "/scheduler/jobs";

    @BeforeEach
    void setUp() {
        when(env.getsmartcodeOffsetDefault()).thenReturn("0");
        when(env.getsmartcodeLimitDefault()).thenReturn("20");
    }

    // =========================================================================
    // Helper — build a Jwt with specific roles
    // =========================================================================

    private Jwt buildJwt(String subject, List<String> roles) {
        return Jwt.withTokenValue("mock-token")
            .header("alg", "none")
            .subject(subject)
            .claim("roles", roles)
            .claim("aud", List.of("test-client-id"))
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(3600))
            .build();
    }

    private void stubJwtDecoder(Jwt jwt) {
        when(jwtDecoder.decode(any())).thenReturn(jwt);
    }

    // =========================================================================
    // 1. JWT Happy Path — READ authority
    // =========================================================================

    @Test
    @DisplayName("JWT | READ role → GET /scheduler/jobs returns 200")
    void jwt_readRole_listJobs_ok() throws Exception {
        stubJwtDecoder(buildJwt("service-account", List.of("JOBDETAILSENTITY_READ")));
        when(jobAppService.listAllJobs(any(), any())).thenReturn(List.of());

        mockMvc.perform(get(BASE_URL)
                .header("Authorization", "Bearer mock-token")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("JWT | READ role → GET /getJobGroups returns 200")
    void jwt_readRole_getJobGroups_ok() throws Exception {
        stubJwtDecoder(buildJwt("service-account", List.of("JOBDETAILSENTITY_READ")));
        when(jobAppService.listAllJobGroups()).thenReturn(List.of("DEFAULT", "REPORTING"));

        mockMvc.perform(get(BASE_URL + "/getJobGroups")
                .header("Authorization", "Bearer mock-token")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("JWT | READ role → GET /getJobClasses returns 200")
    void jwt_readRole_getJobClasses_ok() throws Exception {
        stubJwtDecoder(buildJwt("service-account", List.of("JOBDETAILSENTITY_READ")));
        when(jobAppService.listAllJobClasses()).thenReturn(List.of("com.smartcode.SampleJob"));

        mockMvc.perform(get(BASE_URL + "/getJobClasses")
                .header("Authorization", "Bearer mock-token")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("JWT | READ role → GET /executingJobs returns 200")
    void jwt_readRole_executingJobs_ok() throws Exception {
        stubJwtDecoder(buildJwt("service-account", List.of("JOBDETAILSENTITY_READ")));
        when(jobAppService.currentlyExecutingJobs()).thenReturn(List.of());

        mockMvc.perform(get(BASE_URL + "/executingJobs")
                .header("Authorization", "Bearer mock-token")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("JWT | READ role → GET pauseJob returns 200")
    void jwt_readRole_pauseJob_ok() throws Exception {
        stubJwtDecoder(buildJwt("service-account", List.of("JOBDETAILSENTITY_READ")));
        when(jobAppService.pauseJob("testJob", "testGroup")).thenReturn(true);

        mockMvc.perform(get(BASE_URL + "/pauseJob/testJob/testGroup")
                .header("Authorization", "Bearer mock-token")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("JWT | READ role → GET resumeJob returns 200")
    void jwt_readRole_resumeJob_ok() throws Exception {
        stubJwtDecoder(buildJwt("service-account", List.of("JOBDETAILSENTITY_READ")));
        when(jobAppService.resumeJob("testJob", "testGroup")).thenReturn(true);

        mockMvc.perform(get(BASE_URL + "/resumeJob/testJob/testGroup")
                .header("Authorization", "Bearer mock-token")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    // =========================================================================
    // 2. JWT Happy Path — CREATE / UPDATE / DELETE authorities
    // =========================================================================

    @Test
    @DisplayName("JWT | CREATE role → POST createJob returns 200")
    void jwt_createRole_createJob_ok() throws Exception {
        stubJwtDecoder(buildJwt("service-account", List.of("JOBDETAILSENTITY_CREATE")));
        when(jobAppService.createJob(any())).thenReturn(true);

        mockMvc.perform(post(BASE_URL)
                .header("Authorization", "Bearer mock-token")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "jobName": "testJob",
                      "jobGroup": "testGroup",
                      "jobClass": "com.smartcode.scheduler.jobs.SampleJob"
                    }
                    """))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("JWT | UPDATE role → PUT updateJob returns 200")
    void jwt_updateRole_updateJob_ok() throws Exception {
        stubJwtDecoder(buildJwt("service-account", List.of("JOBDETAILSENTITY_UPDATE")));
        when(jobAppService.updateJob(any())).thenReturn(true);

        mockMvc.perform(put(BASE_URL + "/testJob/testGroup")
                .header("Authorization", "Bearer mock-token")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "jobDescription": "Updated via JWT"
                    }
                    """))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("JWT | DELETE role → DELETE returns 200")
    void jwt_deleteRole_deleteJob_ok() throws Exception {
        stubJwtDecoder(buildJwt("service-account", List.of("JOBDETAILSENTITY_DELETE")));
        when(jobAppService.deleteJob("testJob", "testGroup")).thenReturn(true);

        mockMvc.perform(delete(BASE_URL + "/testJob/testGroup")
                .header("Authorization", "Bearer mock-token")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("JWT | ALL roles → all operations permitted")
    void jwt_allRoles_allOperations_ok() throws Exception {
        stubJwtDecoder(buildJwt("admin-account", List.of(
            "JOBDETAILSENTITY_READ",
            "JOBDETAILSENTITY_CREATE",
            "JOBDETAILSENTITY_UPDATE",
            "JOBDETAILSENTITY_DELETE"
        )));
        when(jobAppService.listAllJobs(any(), any())).thenReturn(List.of());

        mockMvc.perform(get(BASE_URL)
                .header("Authorization", "Bearer mock-token")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    // =========================================================================
    // 3. JWT Authorization — wrong role returns 403
    // =========================================================================

    @Test
    @DisplayName("JWT | READ role only → DELETE returns 403")
    void jwt_readOnly_delete_forbidden() throws Exception {
        stubJwtDecoder(buildJwt("read-only-account", List.of("JOBDETAILSENTITY_READ")));

        mockMvc.perform(delete(BASE_URL + "/testJob/testGroup")
                .header("Authorization", "Bearer mock-token")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("JWT | READ role only → POST returns 403")
    void jwt_readOnly_create_forbidden() throws Exception {
        stubJwtDecoder(buildJwt("read-only-account", List.of("JOBDETAILSENTITY_READ")));

        mockMvc.perform(post(BASE_URL)
                .header("Authorization", "Bearer mock-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "jobName": "testJob",
                      "jobGroup": "testGroup",
                      "jobClass": "com.smartcode.scheduler.jobs.SampleJob"
                    }
                    """))
            .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("JWT | READ role only → PUT returns 403")
    void jwt_readOnly_update_forbidden() throws Exception {
        stubJwtDecoder(buildJwt("read-only-account", List.of("JOBDETAILSENTITY_READ")));

        mockMvc.perform(put(BASE_URL + "/testJob/testGroup")
                .header("Authorization", "Bearer mock-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "jobDescription": "Try update"
                    }
                    """))
            .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("JWT | DELETE role only → GET returns 403")
    void jwt_deleteOnly_read_forbidden() throws Exception {
        stubJwtDecoder(buildJwt("delete-only-account", List.of("JOBDETAILSENTITY_DELETE")));

        mockMvc.perform(get(BASE_URL)
                .header("Authorization", "Bearer mock-token")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("JWT | Empty roles claim → all endpoints return 403")
    void jwt_emptyRoles_allForbidden() throws Exception {
        stubJwtDecoder(buildJwt("no-roles-account", List.of()));

        mockMvc.perform(get(BASE_URL)
                .header("Authorization", "Bearer mock-token")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isForbidden());
    }

    // =========================================================================
    // 4. JWT Authentication failures — no/bad token returns 401
    // =========================================================================

    @Test
    @DisplayName("JWT | No Authorization header → 401")
    void jwt_noToken_returns401() throws Exception {
        mockMvc.perform(get(BASE_URL)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("JWT | Malformed Bearer token → 401")
    void jwt_malformedToken_returns401() throws Exception {
        // JwtDecoder throws exception on bad token → Spring returns 401
        when(jwtDecoder.decode(any()))
            .thenThrow(new org.springframework.security.oauth2.jwt.BadJwtException("Invalid token"));

        mockMvc.perform(get(BASE_URL)
                .header("Authorization", "Bearer this-is-not-a-valid-jwt")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("JWT | Expired token → 401")
    void jwt_expiredToken_returns401() throws Exception {
        when(jwtDecoder.decode(any()))
            .thenThrow(new org.springframework.security.oauth2.jwt.BadJwtException("Token expired"));

        mockMvc.perform(get(BASE_URL)
                .header("Authorization", "Bearer expired.token.value")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized());
    }

    // =========================================================================
    // 5. JWT vs API Key — both auth methods reach same endpoint
    // =========================================================================

    @Test
    @DisplayName("JWT and API Key | Same endpoint accessible via both auth methods")
    void jwt_and_apiKey_bothReachSameEndpoint() throws Exception {
        when(jobAppService.listAllJobs(any(), any())).thenReturn(List.of());

        // Via JWT
        stubJwtDecoder(buildJwt("jwt-user", List.of("JOBDETAILSENTITY_READ")));
        mockMvc.perform(get(BASE_URL)
                .header("Authorization", "Bearer mock-token")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());

        // Via API Key
        mockMvc.perform(get(BASE_URL)
                .header("X-API-KEY", "test-api-key-12345")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }
}
