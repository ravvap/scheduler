package com.smartcode.scheduler.application.trigger.dto;

import java.util.Map;

public class TriggerJobInput {

	/**
	 * Optional extra data merged into the JobDataMap for this single fire only.
	 * If null or empty, the job fires with its existing data.
	 */
	private Map<String, String> jobDataMap;

	public Map<String, String> getJobDataMap() {
		return jobDataMap;
	}

	public void setJobDataMap(Map<String, String> jobDataMap) {
		this.jobDataMap = jobDataMap;
	}
}
