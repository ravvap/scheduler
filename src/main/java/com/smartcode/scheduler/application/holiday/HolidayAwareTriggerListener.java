// application/holiday/HolidayAwareTriggerListener.java
package com.smartcode.scheduler.application.holiday;

import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Date;

@Component
public class HolidayAwareTriggerListener implements TriggerListener {

    private static final Logger log =
            LoggerFactory.getLogger(HolidayAwareTriggerListener.class);

    @Autowired
    private HolidayCalendarService holidayCalendarService;

    @Autowired
    private Scheduler scheduler;

    @Override
    public String getName() {
        return "HolidayAwareTriggerListener";
    }

    /**
     * Called by Quartz just before a job is about to execute.
     *
     * Returns true  → JOB IS SKIPPED for this firing (vetoed).
     *                 We also reschedule the trigger to the adjusted date.
     * Returns false → Job runs normally.
     */
    @Override
    public boolean vetoJobExecution(Trigger trigger, JobExecutionContext context) {

        Date scheduledFireTime = trigger.getNextFireTime() != null
                ? trigger.getNextFireTime()
                : trigger.getStartTime();

        LocalDate fireDate = holidayCalendarService.toLocalDate(scheduledFireTime);

        if (!holidayCalendarService.isNonBusinessDay(fireDate)) {
            return false;   // normal business day — let it run
        }

        // ── Fire date is a holiday; calculate the adjusted date ──────────
        LocalDate adjustedDate = holidayCalendarService.getAdjustedBusinessDay(fireDate);
        TriggerKey triggerKey  = trigger.getKey();

        log.info("[HolidayListener] Trigger [{}/{}]: scheduled date {} is a holiday. " +
                 "Rescheduling to {}.",
                 triggerKey.getName(), triggerKey.getGroup(), fireDate, adjustedDate);

        try {
            Trigger existing = scheduler.getTrigger(triggerKey);
            if (existing == null) {
                log.warn("[HolidayListener] Trigger not found in scheduler: {}", triggerKey);
                return true;    // veto — don't run on the holiday
            }

            // Rebuild the trigger keeping everything except the start time
            Date adjustedStartTime = Date.from(
                adjustedDate.atTime(
                    scheduledFireTime.toInstant()
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalTime()          // preserve original HH:mm:ss
                )
                .atZone(java.time.ZoneId.systemDefault())
                .toInstant()
            );

            Trigger rescheduled = existing.getTriggerBuilder()
                    .startAt(adjustedStartTime)
                    .build();

            scheduler.rescheduleJob(triggerKey, rescheduled);

            log.info("[HolidayListener] Trigger [{}/{}] rescheduled to {}.",
                     triggerKey.getName(), triggerKey.getGroup(), adjustedStartTime);

        } catch (SchedulerException e) {
            log.error("[HolidayListener] Failed to reschedule trigger [{}/{}]: {}",
                      triggerKey.getName(), triggerKey.getGroup(), e.getMessage(), e);
        }

        return true;    // veto: skip execution on the holiday itself
    }

    // ── required interface methods (no-op) ───────────────────────────────────
    @Override
    public void triggerFired(Trigger trigger, JobExecutionContext context) {}

    @Override
    public void triggerMisfired(Trigger trigger) {}

    @Override
    public void triggerComplete(Trigger trigger, JobExecutionContext context,
                                Trigger.CompletedExecutionInstruction instruction) {}
}