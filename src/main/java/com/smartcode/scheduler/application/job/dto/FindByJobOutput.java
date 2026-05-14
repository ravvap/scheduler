package com.smartcode.scheduler.application.job.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class FindByJobOutput {

    private String jobName;
    private String jobGroup;
    private String jobClass;
    private String jobDescription;
    private Boolean isDurable =false;
    private Map<String, String> jobMapData = new HashMap<String, String>();
    private List<FindByTriggerOutput> triggerDetails = new ArrayList<FindByTriggerOutput>();
    private String jobStatus;
 
    public FindByJobOutput() {

    }

	public FindByJobOutput(String jName, String jGroup, String jClass, String jobDescription, Map<String, String> jMapData, List<FindByTriggerOutput> triggerDetails, boolean isDurable, String jobStatus) {
        super();
        this.jobName = jName;
        this.jobGroup = jGroup;
        this.jobClass = jClass;
        this.jobDescription = jobDescription;
        this.jobMapData = jMapData;
        this.isDurable = isDurable;
        this.jobStatus = jobStatus;
        this.setTriggerDetails(triggerDetails);
    }

	public String getJobName() {
		return jobName;
	}

	public void setJobName(String jobName) {
		this.jobName = jobName;
	}

	public String getJobGroup() {
		return jobGroup;
	}

	public void setJobGroup(String jobGroup) {
		this.jobGroup = jobGroup;
	}

	public String getJobClass() {
		return jobClass;
	}

	public void setJobClass(String jobClass) {
		this.jobClass = jobClass;
	}

	public String getJobDescription() {
		return jobDescription;
	}

	public void setJobDescription(String jobDescription) {
		this.jobDescription = jobDescription;
	}

	public Boolean getIsDurable() {
		return isDurable;
	}

	public void setIsDurable(Boolean isDurable) {
		this.isDurable = isDurable;
	}

	public Map<String, String> getJobMapData() {
		return jobMapData;
	}

	public void setJobMapData(Map<String, String> jobMapData) {
		this.jobMapData = jobMapData;
	}

	public List<FindByTriggerOutput> getTriggerDetails() {
		return triggerDetails;
	}

	public void setTriggerDetails(List<FindByTriggerOutput> triggerDetails) {
		this.triggerDetails = triggerDetails;
	}

	public String getJobStatus() {
		return jobStatus;
	}

	public void setJobStatus(String jobStatus) {
		this.jobStatus = jobStatus;
	}

}
