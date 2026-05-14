package com.smartcode.scheduler.samplejobs;

import org.quartz.*;

public class SampleJob implements Job {

	@Override
	public void execute(JobExecutionContext context) {
		  JobKey key = context.getJobDetail().getKey();
	      JobDataMap dataMap = context.getJobDetail().getJobDataMap();
		  String jobValue = dataMap.getString("jobSays");
 
			  System.out.println("executing sampleJob " + jobValue);
  
		
	}

}


