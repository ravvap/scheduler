package com.smartcode.scheduler.jobs;

import com.smartcode.scheduler.application.azure.IAzureTokenService;
import com.smartcode.scheduler.application.azure.AzureTokenService;
import org.quartz.InterruptableJob;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.UnableToInterruptJobException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Abstract base class for all Quartz jobs in this scheduler.
 *
 * Responsibilities:
 *  1. Fetch a valid Bearer token from {@link IAzureTokenService} before execution.
 *  2. Inject the token into the {@link JobExecutionContext} so subclasses can
 *     retrieve it via context.getMergedJobDataMap().getString("bearerToken").
 *  3. Implement {@link InterruptableJob} so the stopJob endpoint can interrupt
 *     long-running jobs cleanly.
 *  4. Handle 401 responses by auto-refreshing the token once and retrying.
 *
 * Usage — extend this class and implement {@link #executeWithToken}:
 * <pre>
 * {@literal @}Component
 * public class ReportJob extends SchedulerJobBase {
 *
 *     {@literal @}Override
 *     protected void executeWithToken(JobExecutionContext context, String bearerToken)
 *             throws JobExecutionException {
 *         // call your downstream API using bearerToken
 *     }
 * }
 * </pre>
 */
public abstract class SchedulerJobBase implements InterruptableJob {

    /** Key used to store the token in the merged JobDataMap. */
    public static final String BEARER_TOKEN_KEY = "bearerToken";

    private static final Logger log = LoggerFactory.getLogger(SchedulerJobBase.class);

    /**
     * Spring cannot inject into Quartz Job instances directly unless a custom
     * JobFactory (SpringBeanJobFactory) is configured — which is the default
     * when using SchedulerFactoryBean with Spring Boot.
     */
    @Autowired
    private IAzureTokenService azureTokenService;

    /** Flipped to true by {@link #interrupt()} so the job can exit its loop. */
    protected volatile boolean interrupted = false;

    // ── Quartz entry point ────────────────────────────────────────────────────

    @Override
    public final void execute(JobExecutionContext context) throws JobExecutionException {

        String jobName  = context.getJobDetail().getKey().getName();
        String jobGroup = context.getJobDetail().getKey().getGroup();

        log.info("[{}::{}] Job starting — fetching Bearer token", jobGroup, jobName);

        String token;
        try {
            token = azureTokenService.getBearerToken();
        } catch (Exception e) {
            log.error("[{}::{}] Failed to obtain Bearer token: {}", jobGroup, jobName, e.getMessage(), e);
            throw new JobExecutionException("Could not obtain Bearer token from Azure: " + e.getMessage(), e);
        }

        // Make the token available to subclasses via the context data map
        context.getMergedJobDataMap().put(BEARER_TOKEN_KEY, token);

        log.info("[{}::{}] Bearer token acquired — delegating to executeWithToken", jobGroup, jobName);

        try {
            executeWithToken(context, token);
        } catch (UnauthorizedException e) {
            // ── 401 auto-retry ─────────────────────────────────────────────
            log.warn("[{}::{}] 401 Unauthorized — forcing token refresh and retrying once",
                     jobGroup, jobName);
            token = azureTokenService.forceRefresh();
            context.getMergedJobDataMap().put(BEARER_TOKEN_KEY, token);
            executeWithToken(context, token);   // retry; if it fails again the exception propagates
        }

        log.info("[{}::{}] Job completed successfully", jobGroup, jobName);
    }

    // ── abstract method subclasses implement ─────────────────────────────────

    /**
     * Implement your job's business logic here.
     *
     * @param context     full Quartz context (JobDataMap, trigger details, etc.)
     * @param bearerToken valid Bearer token to use in downstream HTTP calls
     * @throws JobExecutionException  for fatal job errors (Quartz will log and
     *                                optionally re-fire based on trigger config)
     * @throws UnauthorizedException  throw this if the downstream API returns 401;
     *                                the base class will refresh the token and
     *                                call this method once more automatically
     */
    protected abstract void executeWithToken(JobExecutionContext context, String bearerToken)
            throws JobExecutionException;

    // ── InterruptableJob ──────────────────────────────────────────────────────

    @Override
    public void interrupt() throws UnableToInterruptJobException {
        log.info("[{}] Interrupt signal received", getClass().getSimpleName());
        interrupted = true;
    }

    // ── helper: sentinel exception for 401 auto-retry ────────────────────────

    /**
     * Throw this from {@link #executeWithToken} when the downstream API
     * returns HTTP 401. The base class catches it, refreshes the token,
     * and calls {@link #executeWithToken} once more.
     */
    public static class UnauthorizedException extends JobExecutionException {
        public UnauthorizedException(String msg)                  { super(msg); }
        public UnauthorizedException(String msg, Throwable cause) { super(msg, cause); }
    }
}
