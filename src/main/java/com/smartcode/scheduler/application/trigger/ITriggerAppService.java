package com.smartcode.scheduler.application.trigger;

import java.net.MalformedURLException;
import java.text.ParseException;
import java.util.List;
import java.util.Map;

import org.quartz.SchedulerException;
import org.springframework.data.domain.Pageable;

import com.smartcode.scheduler.application.trigger.dto.*;
import com.smartcode.scheduler.application.trigger.dto.AdHocJobInput;
import com.smartcode.scheduler.commons.search.SearchCriteria;

public interface ITriggerAppService {

    // ── existing methods ──────────────────────────────────────────────────────
    boolean createTrigger(CreateTriggerInput obj) throws SchedulerException;
    boolean updateTrigger(UpdateTriggerInput obj) throws SchedulerException;
    boolean cancelTrigger(String triggerName, String triggerGroup) throws SchedulerException;
    boolean pauseTrigger(String triggerName, String triggerGroup) throws SchedulerException;
    boolean resumeTrigger(String triggerName, String triggerGroup) throws SchedulerException;
    GetTriggerOutput returnTrigger(String triggerName, String triggerGroup) throws SchedulerException;
    List<GetTriggerOutput> listAllTriggers(SearchCriteria search, Pageable pageable) throws MalformedURLException, ParseException;
    List<String> listAllTriggerGroups() throws SchedulerException;
    List<GetJobOutput> executionHistoryByTrigger(String triggerName, String triggerGroup);

    // ── new ad-hoc control methods (UI-driven by jobName + jobGroup) ──────────

    /**
     * Fires the job immediately using its jobName and jobGroup.
     * The job must already be configured in the Quartz tables.
     * The existing schedule is preserved; this is an extra one-off execution.
     *
     * @param input jobName, jobGroup, and optional runtime jobDataMap
     * @return true if the job was fired successfully
     */
    boolean startJobAdhoc(AdHocJobInput input) throws SchedulerException;

    /**
     * Interrupts all currently-running instances of the job identified by
     * jobName and jobGroup.  The job class must implement InterruptableJob.
     *
     * @param input jobName and jobGroup
     * @return true if at least one instance was interrupted
     */
    boolean stopJobAdhoc(AdHocJobInput input) throws SchedulerException;

    // ── trigger-based ad-hoc methods (kept for backward compatibility) ────────

    /**
     * Fires the job associated with the given trigger immediately (one-off),
     * regardless of its existing cron / simple schedule.
     *
     * @param triggerName  name of the trigger whose job to fire
     * @param triggerGroup group of the trigger
     * @param extraData    optional data merged into the JobDataMap for this
     *                     execution only; pass null for no extra data
     * @return true if the job was fired successfully
     */
    boolean triggerJobNow(String triggerName, String triggerGroup,
                          Map<String, String> extraData) throws SchedulerException;

    /**
     * Interrupts all currently-running instances of the job that belongs to
     * the given trigger.  The job class must implement
     * {@link org.quartz.InterruptableJob}.
     *
     * @param triggerName  name of the trigger whose running job to stop
     * @param triggerGroup group of the trigger
     * @return true if at least one instance was interrupted; false if the job
     *         is not running or does not support interruption
     */
    boolean stopJob(String triggerName, String triggerGroup) throws SchedulerException;
}
