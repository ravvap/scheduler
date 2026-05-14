package com.smartcode.scheduler.restcontrollers;

import com.smartcode.scheduler.SchedulerPropertiesConfiguration;
import com.smartcode.scheduler.commons.search.SearchCriteria;
import com.smartcode.scheduler.commons.search.SearchUtils;
import com.smartcode.scheduler.application.trigger.ITriggerAppService;
import com.smartcode.scheduler.application.trigger.dto.*;
import com.smartcode.scheduler.application.trigger.dto.AdHocJobInput;
import com.smartcode.scheduler.commons.search.OffsetBasedPageRequest;

import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import java.net.MalformedURLException;
import java.text.ParseException;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping(value = "/scheduler/triggers")
public class TriggerController {

	@Autowired
	@Qualifier("triggerAppService")
	protected ITriggerAppService triggerAppService;

	@Autowired
	protected SchedulerPropertiesConfiguration env;

    @PreAuthorize("hasAnyAuthority('TRIGGERDETAILSENTITY_CREATE')")
	@RequestMapping(method = RequestMethod.POST, produces = {"application/json"})
	public ResponseEntity<CreateTriggerInput> createTrigger(@RequestBody @Valid CreateTriggerInput obj) throws IOException, SchedulerException {
		if (obj.getJobName() == null || obj.getJobGroup() == null || obj.getTriggerName() == null || obj.getTriggerGroup() == null) {
			throw new IOException("Invalid input");
		}
		boolean status = triggerAppService.createTrigger(obj);
		if(!status) {
			throw new IOException("Invalid input");	
		}
		return new ResponseEntity<>(obj, HttpStatus.OK);
	}

    @PreAuthorize("hasAnyAuthority('TRIGGERDETAILSENTITY_UPDATE')")
	@RequestMapping(value = "/{triggerName}/{triggerGroup}", method = RequestMethod.PUT, produces = {"application/json"})
	public ResponseEntity<String> updateTrigger(@PathVariable String triggerName, @PathVariable String triggerGroup, @RequestBody @Valid UpdateTriggerInput obj) throws SchedulerException, IOException {
		if(triggerName == null || triggerGroup == null) {
			throw new IOException("Invalid input");
		}
		obj.setTriggerName(triggerName);
		obj.setTriggerGroup(triggerGroup);
		boolean status = triggerAppService.updateTrigger(obj);
		if(!status) {
			throw new EntityNotFoundException("There does not exist a trigger ");
		}
		return new ResponseEntity<>("Trigger Updation Status " + status, HttpStatus.OK);
	}
    
    @PreAuthorize("hasAnyAuthority('TRIGGERDETAILSENTITY_READ')")
	@RequestMapping(value = "/{triggerName}/{triggerGroup}", method = RequestMethod.GET, produces = {"application/json"})
	public ResponseEntity<GetTriggerOutput> returnTrigger(@PathVariable String triggerName, @PathVariable String triggerGroup) throws SchedulerException, IOException {
		if(triggerName == null || triggerGroup == null) {
			throw new IOException("Invalid input");
		}
		GetTriggerOutput output = triggerAppService.returnTrigger(triggerName, triggerGroup);
		if(output == null) {
			throw new EntityNotFoundException(String.format("There does not exist a trigger with a triggerName=%s and triggerGroup=%s", triggerName , triggerGroup));
		}
		return new ResponseEntity<>(output, HttpStatus.OK);
	}
  
    @PreAuthorize("hasAnyAuthority('TRIGGERDETAILSENTITY_READ')")
	@RequestMapping(method = RequestMethod.GET, produces = {"application/json"})
	public ResponseEntity<List<GetTriggerOutput>> listAllTriggers(@RequestParam(value = "search", required=false) String search, @RequestParam(value = "offset", required=false) String offset, @RequestParam(value = "limit", required=false) String limit, Sort sort) throws MalformedURLException, ParseException {
		if (offset == null) { offset = env.getsmartcodeOffsetDefault(); }
		if (limit == null) { limit = env.getsmartcodeLimitDefault(); }
		
		Pageable offsetPageable = new OffsetBasedPageRequest(Integer.parseInt(offset), Integer.parseInt(limit), sort);
		SearchCriteria searchCriteria = SearchUtils.generateSearchCriteriaObject(search);
		List<GetTriggerOutput> list = triggerAppService.listAllTriggers(searchCriteria, offsetPageable);
		return new ResponseEntity<>(list, HttpStatus.OK);
	}

    @PreAuthorize("hasAnyAuthority('TRIGGERDETAILSENTITY_READ')")
	@RequestMapping(value = "/getTriggerGroups", method = RequestMethod.GET, produces = {"application/json"})
	public ResponseEntity<List<String>> listAllTriggerGroups() throws SchedulerException {
		List<String> list = triggerAppService.listAllTriggerGroups();
		return new ResponseEntity<>(list, HttpStatus.OK);
	}

    @PreAuthorize("hasAnyAuthority('TRIGGERDETAILSENTITY_READ')")
	@RequestMapping(value = "/pauseTrigger/{triggerName}/{triggerGroup}", method = RequestMethod.GET, produces = {"application/json"})
	public ResponseEntity<Boolean> pauseTrigger(@PathVariable String triggerName, @PathVariable String triggerGroup) throws SchedulerException, IOException {
		if(triggerName == null || triggerGroup == null) {
			throw new IOException("Invalid input");
		}
		boolean status = triggerAppService.pauseTrigger(triggerName, triggerGroup);
		if(!status) {
			throw new EntityNotFoundException(String.format("There does not exist a trigger with a triggerName=%s and triggerGroup=%s", triggerName , triggerGroup));
		}
		return new ResponseEntity<>(status, HttpStatus.OK);
	}

    @PreAuthorize("hasAnyAuthority('TRIGGERDETAILSENTITY_READ')")
	@RequestMapping(value = "/resumeTrigger/{triggerName}/{triggerGroup}", method = RequestMethod.GET, produces = {"application/json"})
	public ResponseEntity<Boolean> resumeTrigger(@PathVariable String triggerName, @PathVariable String triggerGroup) throws SchedulerException, IOException {
		if(triggerName == null || triggerGroup == null) {
			throw new IOException("Invalid input");
		}
		boolean status = triggerAppService.resumeTrigger(triggerName, triggerGroup);
		if(!status) {
			throw new EntityNotFoundException(String.format("There does not exist a trigger with a triggerName=%s and triggerGroup=%s", triggerName , triggerGroup));
		}
		return new ResponseEntity<>(status, HttpStatus.OK);
	}

    @PreAuthorize("hasAnyAuthority('TRIGGERDETAILSENTITY_DELETE')")
	@RequestMapping(value = "/{triggerName}/{triggerGroup}", method = RequestMethod.DELETE, produces = {"application/json"})
	public ResponseEntity<Boolean> cancelTrigger(@PathVariable String triggerName, @PathVariable String triggerGroup) throws SchedulerException, IOException {
		if(triggerName == null || triggerGroup == null) {
			throw new IOException("Invalid input");
		}
		boolean status = triggerAppService.cancelTrigger(triggerName, triggerGroup);
		if(!status) {
			throw new EntityNotFoundException(String.format("There does not exist a trigger with a triggerName=%s and triggerGroup=%s", triggerName , triggerGroup));
		}
		return new ResponseEntity<>(status, HttpStatus.OK);
	}

    @PreAuthorize("hasAnyAuthority('TRIGGERDETAILSENTITY_READ')")
	@RequestMapping(value = "/{triggerName}/{triggerGroup}/jobExecutionHistory", method = RequestMethod.GET, produces = {"application/json"})
	public ResponseEntity<List<GetJobOutput>> executionHistoryByTrigger(@PathVariable String triggerName, @PathVariable String triggerGroup) throws IOException {
		if(triggerName == null || triggerGroup == null) {
			throw new IOException("Invalid input");
		}
		return new ResponseEntity<>(triggerAppService.executionHistoryByTrigger(triggerName, triggerGroup), HttpStatus.OK);
	}

	// ─────────────────────────────────────────────────────────────────────────
	// NEW: UI-DRIVEN AD-HOC JOB START
	// POST /scheduler/triggers/startJob
	//
	// The job and trigger must already exist in the Quartz tables.
	// Body: { "jobName": "myJob", "jobGroup": "myGroup",
	//         "jobDataMap": { "key": "value" } }   ← jobDataMap is optional
	// ─────────────────────────────────────────────────────────────────────────
    @PreAuthorize("hasAnyAuthority('TRIGGERDETAILSENTITY_UPDATE')")
	@RequestMapping(value = "/startJob", method = RequestMethod.POST, produces = {"application/json"})
	public ResponseEntity<String> startJobAdhoc(
			@RequestBody @Valid AdHocJobInput input) throws SchedulerException {

		boolean status = triggerAppService.startJobAdhoc(input);

		if (!status) {
			throw new EntityNotFoundException(
				String.format("Job not found in Quartz tables: jobName=%s jobGroup=%s",
					input.getJobName(), input.getJobGroup()));
		}

		return new ResponseEntity<>(
			String.format("Job [%s / %s] started ad-hoc successfully", input.getJobName(), input.getJobGroup()),
			HttpStatus.OK);
	}

	// ─────────────────────────────────────────────────────────────────────────
	// NEW: UI-DRIVEN AD-HOC JOB STOP
	// POST /scheduler/triggers/stopJob
	//
	// Sends an interrupt signal to all running instances of the given job.
	// The job class must implement org.quartz.InterruptableJob.
	// Body: { "jobName": "myJob", "jobGroup": "myGroup" }
	// ─────────────────────────────────────────────────────────────────────────
    @PreAuthorize("hasAnyAuthority('TRIGGERDETAILSENTITY_UPDATE')")
	@RequestMapping(value = "/stopJob", method = RequestMethod.POST, produces = {"application/json"})
	public ResponseEntity<String> stopJobAdhoc(
			@RequestBody @Valid AdHocJobInput input) throws SchedulerException {

		boolean status = triggerAppService.stopJobAdhoc(input);

		if (!status) {
			// 409 so the UI can distinguish "not running" from a server error
			return new ResponseEntity<>(
				String.format("Job [%s / %s] has no running instance to stop, " +
					"or does not implement InterruptableJob.",
					input.getJobName(), input.getJobGroup()),
				HttpStatus.CONFLICT);
		}

		return new ResponseEntity<>(
			String.format("Job [%s / %s] interrupt signal sent successfully", input.getJobName(), input.getJobGroup()),
			HttpStatus.OK);
	}

	// ─────────────────────────────────────────────────────────────────────────
	// EXISTING: TRIGGER-BASED AD-HOC FIRE (kept for backward compatibility)
	// ─────────────────────────────────────────────────────────────────────────

	// ─────────────────────────────────────────────────────────────────────────
	// NEW: AD-HOC JOB START
	// POST /scheduler/triggers/{triggerName}/{triggerGroup}/triggerNow
	//
	// Fires the job associated with this trigger immediately, in addition to
	// any existing schedule.  An optional JSON body can supply extra job data:
	//   { "jobDataMap": { "key": "value" } }
	// ─────────────────────────────────────────────────────────────────────────
    @PreAuthorize("hasAnyAuthority('TRIGGERDETAILSENTITY_UPDATE')")
	@RequestMapping(value = "/{triggerName}/{triggerGroup}/triggerNow", method = RequestMethod.POST, produces = {"application/json"})
	public ResponseEntity<String> triggerJobNow(
			@PathVariable String triggerName,
			@PathVariable String triggerGroup,
			@RequestBody(required = false) TriggerJobInput input)
			throws SchedulerException, IOException {

		if (triggerName == null || triggerGroup == null) {
			throw new IOException("Invalid input");
		}

		boolean status = triggerAppService.triggerJobNow(
				triggerName,
				triggerGroup,
				input != null ? input.getJobDataMap() : null);

		if (!status) {
			throw new EntityNotFoundException(
				String.format("Could not trigger job for triggerName=%s and triggerGroup=%s. " +
					"Trigger or job may not exist.", triggerName, triggerGroup));
		}

		return new ResponseEntity<>(
			String.format("Job fired ad-hoc for trigger [%s / %s]", triggerName, triggerGroup),
			HttpStatus.OK);
	}

	// ─────────────────────────────────────────────────────────────────────────
	// NEW: AD-HOC JOB STOP (interrupt)
	// POST /scheduler/triggers/{triggerName}/{triggerGroup}/stopNow
	//
	// Interrupts every currently-running instance of the job that belongs to
	// this trigger.  The job class MUST implement InterruptableJob; otherwise
	// the call returns 409 CONFLICT.
	// ─────────────────────────────────────────────────────────────────────────
    @PreAuthorize("hasAnyAuthority('TRIGGERDETAILSENTITY_UPDATE')")
	@RequestMapping(value = "/{triggerName}/{triggerGroup}/stopNow", method = RequestMethod.POST, produces = {"application/json"})
	public ResponseEntity<String> stopJob(
			@PathVariable String triggerName,
			@PathVariable String triggerGroup)
			throws SchedulerException, IOException {

		if (triggerName == null || triggerGroup == null) {
			throw new IOException("Invalid input");
		}

		boolean status = triggerAppService.stopJob(triggerName, triggerGroup);

		if (!status) {
			// Job not running, or not interruptable — return 409 so the caller knows
			return new ResponseEntity<>(
				String.format("No running instance could be stopped for trigger [%s / %s]. " +
					"Job may not be running or does not implement InterruptableJob.",
					triggerName, triggerGroup),
				HttpStatus.CONFLICT);
		}

		return new ResponseEntity<>(
			String.format("Job interrupt signal sent for trigger [%s / %s]", triggerName, triggerGroup),
			HttpStatus.OK);
	}
}
