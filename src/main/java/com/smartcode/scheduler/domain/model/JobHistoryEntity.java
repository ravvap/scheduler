package com.smartcode.scheduler.domain.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "job_history")
@Getter @Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
public class JobHistoryEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	
    @Id
    @EqualsAndHashCode.Include()
    @Column(name = "Id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Basic
    @Column(name = "job_name", nullable = false, length = 256)
    private String jobName;
    
    @Basic
    @Column(name = "job_description", nullable = true, length = 1024)
    private String jobDescription;

    @Basic
    @Column(name = "job_group", nullable = false, length = 256)
    private String jobGroup;
    
    @Basic
    @Column(name = "job_class", nullable = false, length = 256)
    private String jobClass;

    @Basic
    @Column(name = "fired_time", nullable = false)
    private Date firedTime;

    @Basic
    @Column(name = "finished_time", nullable = true)
    private Date finishedTime;
    
    @Basic
    @Column(name = "trigger_name", nullable = false, length = 256)
    private String triggerName;

    @Basic
    @Column(name = "trigger_group", nullable = false, length = 256)
    private String triggerGroup;

    @Basic
    @Column(name = "duration", nullable = false, length = 256)
    private String duration;
    
    @Basic
    @Column(name = "job_status", nullable = false, length = 256)
    private String jobStatus;
    
    @Basic
    @Column(name = "job_map_data", nullable = true, length = 256)
    private String jobMapData;

	/*
	 * @Override public boolean equals(Object o) { if (this == o) return true; if
	 * (!(o instanceof JobHistoryEntity)) return false; JobHistoryEntity that =
	 * (JobHistoryEntity) o; return id != null && id.equals(that.id);
	 * 
	 * }
	 */

	/*
	 * @Override public int hashCode() { return 31;
	 * 
	 * }
	 */
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getJobName() {
		return jobName;
	}

	public void setJobName(String jobName) {
		this.jobName = jobName;
	}

	public String getJobDescription() {
		return jobDescription;
	}

	public void setJobDescription(String jobDescription) {
		this.jobDescription = jobDescription;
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

	public Date getFiredTime() {
		return firedTime;
	}

	public void setFiredTime(Date firedTime) {
		this.firedTime = firedTime;
	}

	public Date getFinishedTime() {
		return finishedTime;
	}

	public void setFinishedTime(Date finishedTime) {
		this.finishedTime = finishedTime;
	}

	public String getTriggerName() {
		return triggerName;
	}

	public void setTriggerName(String triggerName) {
		this.triggerName = triggerName;
	}

	public String getTriggerGroup() {
		return triggerGroup;
	}

	public void setTriggerGroup(String triggerGroup) {
		this.triggerGroup = triggerGroup;
	}

	public String getDuration() {
		return duration;
	}

	public void setDuration(String duration) {
		this.duration = duration;
	}

	public String getJobStatus() {
		return jobStatus;
	}

	public void setJobStatus(String jobStatus) {
		this.jobStatus = jobStatus;
	}

	public String getJobMapData() {
		return jobMapData;
	}

	public void setJobMapData(String jobMapData) {
		this.jobMapData = jobMapData;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}
    
    
    
}
