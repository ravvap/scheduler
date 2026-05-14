// config/QuartzHolidayListenerConfig.java
package com.smartcode.scheduler.config;

import com.smartcode.scheduler.application.holiday.HolidayAwareTriggerListener;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class QuartzHolidayListenerConfig {

    @Autowired
    private Scheduler scheduler;

    @Autowired
    private HolidayAwareTriggerListener holidayAwareTriggerListener;

    /**
     * Register the listener after Spring fully starts so the Scheduler bean
     * and all repositories are ready.
     *
     * Using a global matcher means it applies to EVERY trigger automatically —
     * no per-trigger configuration needed.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void registerHolidayListener() throws SchedulerException {
        scheduler.getListenerManager()
                 .addTriggerListener(
                     holidayAwareTriggerListener,
                     org.quartz.impl.matchers.EverythingMatcher.allTriggers()
                 );
    }
}