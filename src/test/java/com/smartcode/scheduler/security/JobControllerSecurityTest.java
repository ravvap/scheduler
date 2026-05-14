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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = JobController.class)
@Import(TestSecurityConfig.class)
@TestPropertySource(properties = {
    "api.key=test-api-key-12345",
    "smartcode.offset-default=0",
    "smartcode.limit-default=20"
})
class JobControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean(name = "jobAppService")
    private IJobAppService jobAppService;

    @MockBean
    private SchedulerPropertiesConfiguration env;

    private static final String VALID_API_KEY   = "test-api-key-12345";
    private static final String INVALID_API_KEY = "wrong-key-99999";
    private static final String BASE_URL        = "/scheduler/jobs";

    @BeforeEach
    void setUp() {
        when(env.getsmartcodeOffsetDefault()).thenReturn("0");
        when(env.getsmartcodeLimitDefault()).thenReturn("20");
    }

    // =========================================================================
    // Rule: GET requests must NOT send Content-Type (controller uses consumes=json)
    //       POST/PUT requests MUST send Content-Type: application/json
    //       DELETE requests must NOT send Content-Type
    // =========================================================================

    // -------------------------------------------------------------------------
    // API KEY — Happy Path
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("API Key | Valid key → GET /scheduler/jobs returns 200")
    void apiKey_validKey_listJobs_ok() throws Exception {
        when(jobAppService.listAllJobs(any(), any())).thenReturn(List.of());

        mockMvc.perform(get(BASE_URL)
                .header("X-API-KEY", VALID_API_KEY)
                // ✅ No contentType() on GET — controller's consumes only applies to request body
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("API Key | Valid key → GET /getJobGroups returns 200")
    void apiKey_validKey_getJobGroups_ok() throws Exception {
        when(jobAppService.listAllJobGroups()).thenReturn(List.of("group1", "group2"));

        mockMvc.perform(get(BASE_URL + "/getJobGroups")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("API Key | Valid key → GET /getJobClasses returns 200")
    void apiKey_validKey_getJobClasses_ok() throws Exception {
        when(jobAppService.listAllJobClasses()).thenReturn(List.of("com.smartcode.SampleJob"));

        mockMvc.perform(get(BASE_URL + "/getJobClasses")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("API Key | Valid key → GET /executingJobs returns 200")
    void apiKey_validKey_executingJobs_ok() throws Exception {
        when(jobAppService.currentlyExecutingJobs()).thenReturn(List.of());

        mockMvc.perform(get(BASE_URL + "/executingJobs")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("API Key | Valid key → GET pauseJob returns 200")
    void apiKey_validKey_pauseJob_ok() throws Exception {
        when(jobAppService.pauseJob("testJob", "testGroup")).thenReturn(true);

        mockMvc.perform(get(BASE_URL + "/pauseJob/testJob/testGroup")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("API Key | Valid key → GET resumeJob returns 200")
    void apiKey_validKey_resumeJob_ok() throws Exception {
        when(jobAppService.resumeJob("testJob", "testGroup")).thenReturn(true);

        mockMvc.perform(get(BASE_URL + "/resumeJob/testJob/testGroup")
                .header("X-API-KEY", VALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("API Key | Valid key → POST createJob returns 200")
    void apiKey_validKey_createJob_ok() throws Exception {
        when(jobAppService.createJob(any())).thenReturn(true);

        mockMvc.perform(post(BASE_URL)
                .header("X-API-KEY", VALID_API_KEY)
                .contentType(MediaType.APPLICATION_JSON)   // ✅ POST has body — Content-Type required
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
    @DisplayName("API Key | Valid key → PUT updateJob returns 200")
    void apiKey_validKey_updateJob_ok() throws Exception {
        when(jobAppService.updateJob(any())).thenReturn(true);

        mockMvc.perform(put(BASE_URL + "/testJob/testGroup")
                .header("X-API-KEY", VALID_API_KEY)
                .contentType(MediaType.APPLICATION_JSON)   // ✅ PUT has body — Content-Type required
                .accept(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "jobDescription": "Updated",
                      "isDurable": false
                    }
                    """))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("API Key | Valid key → DELETE returns 200")
    void apiKey_validKey_deleteJob_ok() throws Exception {
        when(jobAppService.deleteJob("testJob", "testGroup")).thenReturn(true);

        mockMvc.perform(delete(BASE_URL + "/testJob/testGroup")
                .header("X-API-KEY", VALID_API_KEY))
                // ✅ No contentType() on DELETE — no body
            .andExpect(status().isOk());
    }

    // -------------------------------------------------------------------------
    // API KEY — Negative Tests
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("API Key | No credentials → 401")
    void apiKey_noCredentials_returns401() throws Exception {
        mockMvc.perform(get(BASE_URL)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("API Key | Wrong key → 401")
    void apiKey_wrongKey_returns401() throws Exception {
        mockMvc.perform(get(BASE_URL)
                .header("X-API-KEY", INVALID_API_KEY)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("API Key | Empty key → 401")
    void apiKey_emptyKey_returns401() throws Exception {
        mockMvc.perform(get(BASE_URL)
                .header("X-API-KEY", "")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // Role-Based Authorization via @WithMockUser
    // -------------------------------------------------------------------------

    @Test
    @WithMockUser(authorities = "JOBDETAILSENTITY_READ")
    @DisplayName("Role | READ → GET /scheduler/jobs returns 200")
    void role_read_listJobs_ok() throws Exception {
        when(jobAppService.listAllJobs(any(), any())).thenReturn(List.of());

        mockMvc.perform(get(BASE_URL)
                // ✅ No contentType() on GET
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "JOBDETAILSENTITY_READ")
    @DisplayName("Role | READ only → DELETE returns 403")
    void role_readOnly_delete_forbidden() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/testJob/testGroup"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "JOBDETAILSENTITY_READ")
    @DisplayName("Role | READ only → PUT returns 403")
    void role_readOnly_update_forbidden() throws Exception {
        mockMvc.perform(put(BASE_URL + "/testJob/testGroup")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "JOBDETAILSENTITY_READ")
    @DisplayName("Role | READ only → POST returns 403")
    void role_readOnly_create_forbidden() throws Exception {
        mockMvc.perform(post(BASE_URL)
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
    @WithMockUser(authorities = "JOBDETAILSENTITY_DELETE")
    @DisplayName("Role | DELETE authority → DELETE returns 200")
    void role_delete_deleteJob_ok() throws Exception {
        when(jobAppService.deleteJob("testJob", "testGroup")).thenReturn(true);

        mockMvc.perform(delete(BASE_URL + "/testJob/testGroup"))
            .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "JOBDETAILSENTITY_CREATE")
    @DisplayName("Role | CREATE authority → POST returns 200")
    void role_create_createJob_ok() throws Exception {
        when(jobAppService.createJob(any())).thenReturn(true);

        mockMvc.perform(post(BASE_URL)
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
    @WithMockUser(authorities = "JOBDETAILSENTITY_UPDATE")
    @DisplayName("Role | UPDATE authority → PUT returns 200")
    void role_update_updateJob_ok() throws Exception {
        when(jobAppService.updateJob(any())).thenReturn(true);

        mockMvc.perform(put(BASE_URL + "/testJob/testGroup")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "jobDescription": "Updated"
                    }
                    """))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Role | No auth → 401")
    void role_noAuth_returns401() throws Exception {
        mockMvc.perform(get(BASE_URL + "/executingJobs")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // ApiKeyAuthFilter — pure unit tests (no Spring context needed)
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Filter | Valid key → SecurityContext populated, chain called")
    void filter_validKey_setsAuthentication() throws Exception {
        var filter   = new ApiKeyAuthFilter(VALID_API_KEY);
        var request  = new org.springframework.mock.web.MockHttpServletRequest();
        var response = new org.springframework.mock.web.MockHttpServletResponse();
        var chain    = mock(jakarta.servlet.FilterChain.class);

        request.addHeader("X-API-KEY", VALID_API_KEY);
        filter.doFilterInternal(request, response, chain);

        verify(chain, times(1)).doFilter(request, response);
        var auth = org.springframework.security.core.context
            .SecurityContextHolder.getContext().getAuthentication();
        assert auth != null && auth.isAuthenticated();
    }

    @Test
    @DisplayName("Filter | Wrong key → 401, chain never called")
    void filter_invalidKey_returns401() throws Exception {
        var filter   = new ApiKeyAuthFilter(VALID_API_KEY);
        var request  = new org.springframework.mock.web.MockHttpServletRequest();
        var response = new org.springframework.mock.web.MockHttpServletResponse();
        var chain    = mock(jakarta.servlet.FilterChain.class);

        request.addHeader("X-API-KEY", INVALID_API_KEY);
        filter.doFilterInternal(request, response, chain);

        verify(chain, never()).doFilter(any(), any());
        assert response.getStatus() == 401;
    }

    @Test
    @DisplayName("Filter | No key header → chain continues to JWT handler")
    void filter_noKey_passesThrough() throws Exception {
        var filter   = new ApiKeyAuthFilter(VALID_API_KEY);
        var request  = new org.springframework.mock.web.MockHttpServletRequest();
        var response = new org.springframework.mock.web.MockHttpServletResponse();
        var chain    = mock(jakarta.servlet.FilterChain.class);

        filter.doFilterInternal(request, response, chain);

        verify(chain, times(1)).doFilter(request, response);
    }
}
