package com.smartcode.scheduler.jobs;

import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * Example scheduled job.
 *
 * Demonstrates the pattern every job in this project follows:
 *  1. Extend {@link SchedulerJobBase}  — token is injected automatically.
 *  2. Implement {@link #executeWithToken} — use the token in your HTTP call.
 *  3. Throw {@link UnauthorizedException} on 401 — base class retries once.
 *  4. Check {@code interrupted} flag in long loops — honours the stopJob endpoint.
 *
 * Register this job in the Quartz tables (QRTZ_JOB_DETAILS) with:
 *   JOB_CLASS_NAME = com.smartcode.scheduler.jobs.ExampleScheduledJob
 */
@Component
public class ExampleScheduledJob extends SchedulerJobBase {

    private static final Logger log = LoggerFactory.getLogger(ExampleScheduledJob.class);

    /** URL of the downstream service to call — typically from JobDataMap or config. */
    private static final String DOWNSTREAM_API_URL = "https://api.example.com/process";

    @Autowired
    private RestTemplate restTemplate;

    @Override
    protected void executeWithToken(JobExecutionContext context, String bearerToken)
            throws JobExecutionException {

        // ── read any runtime parameters from the merged JobDataMap ─────────
        String jobName  = context.getJobDetail().getKey().getName();
        String jobGroup = context.getJobDetail().getKey().getGroup();
        String reportDate = context.getMergedJobDataMap().getString("reportDate");

        log.info("[{}::{}] Invoking downstream API. reportDate={}", jobGroup, jobName, reportDate);

        // ── build request with Bearer token ───────────────────────────────
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(bearerToken);          // sets "Authorization: Bearer <token>"
        headers.set("Content-Type", "application/json");

        String requestBody = String.format("{\"reportDate\":\"%s\"}", reportDate);
        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

        try {
            // ── call downstream service ───────────────────────────────────
            ResponseEntity<String> response =
                    restTemplate.exchange(DOWNSTREAM_API_URL, HttpMethod.POST, request, String.class);

            log.info("[{}::{}] Downstream API responded: status={} body={}",
                     jobGroup, jobName, response.getStatusCode(), response.getBody());

        } catch (HttpClientErrorException.Unauthorized e) {
            // ── 401 → base class will refresh token and retry once ────────
            throw new UnauthorizedException("Downstream API returned 401", e);

        } catch (Exception e) {
            log.error("[{}::{}] Downstream API call failed: {}", jobGroup, jobName, e.getMessage(), e);
            throw new JobExecutionException("Downstream API call failed: " + e.getMessage(), e);
        }

        // ── example: long-running loop that respects interrupt ────────────
        // for (Item item : largeList) {
        //     if (interrupted) {
        //         log.warn("[{}::{}] Job interrupted — stopping early", jobGroup, jobName);
        //         break;
        //     }
        //     process(item);
        // }
    }
}
