package com.JobManagement.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.JobManagement.dto.DeleteResponseDto;
import com.JobManagement.dto.JobResponsedto;
import com.JobManagement.dto.JobsDto;
import com.JobManagement.dto.UpdateRequestDto;
import com.JobManagement.entity.JobsEntity;
import com.JobManagement.entity.Visibility;
import com.JobManagement.exception.JobIdAlreadyExistException;
import com.JobManagement.exception.JobNotFoundException;
import com.JobManagement.service.JobsService;

@RestController
@RequestMapping("/api/jobs")
public class JobsController {

	private final JobsService jobService;

	public JobsController(JobsService jobService) {
		this.jobService = jobService;
	}

	@PostMapping("/addJob")
	public ResponseEntity<JobResponsedto> createJob(@RequestBody JobsDto dto) throws JobIdAlreadyExistException {
		return jobService.createJob(dto);
	}

	@GetMapping("/getAllJobs")
	public List<JobsEntity> listJobs(@RequestParam(required = false) String status,
			@RequestParam(required = false) Visibility visibility) {
		return jobService.listJobs(status, visibility);
	}

	@GetMapping("/getByJobId/{jobId}")
	public JobsEntity getJob(@PathVariable Long jobId) throws JobNotFoundException {
		return jobService.getJob(jobId);
	}

	@PutMapping("/updateById/{jobId}")
	public ResponseEntity<JobResponsedto> updateJob(@PathVariable Long jobId, @RequestBody UpdateRequestDto update)
			throws JobNotFoundException {
		return jobService.updateJob(jobId, update);
	}

	@DeleteMapping("/delete/{jobId}")
	public ResponseEntity<DeleteResponseDto> archiveJob(@PathVariable Long jobId) throws JobNotFoundException {
		return jobService.archiveJob(jobId);
	}

	@DeleteMapping("/deleteAllJobs")
	public String deleteAllJobs() {
		return jobService.deleteAllJobs();
	}

	@PutMapping("/{jobId}/assign")
	public ResponseEntity<JobResponsedto> assignJob(@PathVariable Long jobId, @RequestBody List<Long> userIds)
			throws JobNotFoundException {
		return jobService.assignJob(jobId, userIds);
	}

}