package com.smartcode.scheduler.application.trigger.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

/**
 * Input DTO for ad-hoc job control (start / stop).
 * The job and its trigger must already exist in the Quartz tables.
 */
public class AdHocJobInput {

    @NotBlank(message = "jobName is required")
    private String jobName;

    @NotBlank(message = "jobGroup is required")
    private String jobGroup;

    /**
     * Optional key-value pairs merged into the JobDataMap for this single
     * execution only.  Ignored on stop requests.
     */
    private Map<String, String> jobDataMap;

    public String getJobName() { return jobName; }
    public void setJobName(String jobName) { this.jobName = jobName; }

    public String getJobGroup() { return jobGroup; }
    public void setJobGroup(String jobGroup) { this.jobGroup = jobGroup; }

    public Map<String, String> getJobDataMap() { return jobDataMap; }
    public void setJobDataMap(Map<String, String> jobDataMap) { this.jobDataMap = jobDataMap; }
}
