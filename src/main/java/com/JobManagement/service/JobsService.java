package com.JobManagement.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.JobManagement.dto.DeleteResponseDto;
import com.JobManagement.dto.JobResponsedto;
import com.JobManagement.dto.JobsDto;
import com.JobManagement.dto.UpdateRequestDto;
import com.JobManagement.entity.JobsEntity;
import com.JobManagement.entity.JobStatus;
import com.JobManagement.entity.Visibility;
import com.JobManagement.exception.JobIdAlreadyExistException;
import com.JobManagement.exception.JobNotFoundException;
import com.JobManagement.repository.JobsRepository;

@Service
@Transactional
public class JobsService {

	private final JobsRepository jobRepo;

	public JobsService(JobsRepository jobRepo) {
		this.jobRepo = jobRepo;
	}

	public ResponseEntity<JobResponsedto> createJob(JobsDto request) throws JobIdAlreadyExistException {
		if (request.getJobId() != null && jobRepo.existsById(request.getJobId())) {
			throw new JobIdAlreadyExistException("Given Job ID already exists, please use another one.");
		}

		JobsEntity jobEntity = new JobsEntity();
		jobEntity.setTitle(request.getTitle());
		jobEntity.setDescription(request.getDescription());
		jobEntity.setDepartment(request.getDepartment());
		jobEntity.setJobRole(request.getJobRole());
		jobEntity.setLocation(request.getLocation());
		jobEntity.setStatus(request.getStatus() != null ? JobStatus.valueOf(request.getStatus()) : JobStatus.ACTIVE);
		jobEntity.setCreatedAt(LocalDateTime.now());
		jobEntity.setExpiryDate(request.getExpiryDate());
		jobEntity.setVisibility(request.getVisibility() != null ? request.getVisibility() : Visibility.INTERNAL);

		JobsEntity saved = jobRepo.save(jobEntity);
		System.out.println("Job created successfully with ID: " + saved.getJobId());

		JobResponsedto dto = mapToDto(saved);
		return new ResponseEntity<>(dto, HttpStatus.CREATED);
	}

	@Transactional(readOnly = true)
	public List<JobsEntity> listJobs(String status, Visibility visibility) {
		if (status != null) {
			return jobRepo.findByStatusAndArchivedFalse(JobStatus.valueOf(status.toUpperCase()));
		}
		if (visibility != null) {
			return jobRepo.findByVisibilityAndArchivedFalse(visibility);
		}
		return jobRepo.findByArchivedFalse();
	}

	@Transactional(readOnly = true)
	public JobsEntity getJob(Long jobId) throws JobNotFoundException {
		return jobRepo.findByJobIdAndArchivedFalse(jobId)
				.orElseThrow(() -> new JobNotFoundException("Job not found with given JobId: " + jobId));
	}

	public ResponseEntity<JobResponsedto> updateJob(Long jobId, UpdateRequestDto update) throws JobNotFoundException {
		JobsEntity existing = jobRepo.findById(jobId)
				.orElseThrow(() -> new JobNotFoundException("Job not found with given JobId: " + jobId));

		// Update only non-null fields
		if (update.getTitle() != null) {
			existing.setTitle(update.getTitle());
		}
		if (update.getDescription() != null) {
			existing.setDescription(update.getDescription());
		}
		if (update.getDepartment() != null) {
			existing.setDepartment(update.getDepartment());
		}
		if (update.getJobRole() != null) {
			existing.setJobRole(update.getJobRole());
		}
		if (update.getLocation() != null) {
			existing.setLocation(update.getLocation());
		}
		if (update.getStatus() != null) {
			existing.setStatus(JobStatus.valueOf(update.getStatus()));
		}
		if (update.getExpiryDate() != null) {
			existing.setExpiryDate(update.getExpiryDate());
		}
		if (update.getVisibility() != null) {
			existing.setVisibility(update.getVisibility());
		}

		JobsEntity updated = jobRepo.save(existing);
		System.out.println("Job updated successfully with ID: " + updated.getJobId());
		
		return new ResponseEntity<>(mapToDto(updated), HttpStatus.ACCEPTED);
	}

	public ResponseEntity<DeleteResponseDto> archiveJob(Long jobId) throws JobNotFoundException {
		JobsEntity existing = jobRepo.findById(jobId)
				.orElseThrow(() -> new JobNotFoundException("Job not found with given JobId: " + jobId));
		
		existing.setArchived(true);
		existing.setStatus(JobStatus.ARCHIVED);
		jobRepo.save(existing);

		System.out.println("Job archived successfully with ID: " + existing.getJobId());

		DeleteResponseDto resp = new DeleteResponseDto(
			existing.getJobId(),
			existing.getTitle(),
			existing.getDescription(),
			existing.getLocation(),
			existing.getJobRole()
		);

		return new ResponseEntity<>(resp, HttpStatus.OK);
	}

	public ResponseEntity<JobResponsedto> assignJob(Long jobId, List<Long> userIds) throws JobNotFoundException {
	    JobsEntity existing = jobRepo.findById(jobId)
	            .orElseThrow(() -> new JobNotFoundException("Job not found with given JobId: " + jobId));

	    existing.getAssignedUserIds().addAll(userIds); // add new users
	    JobsEntity saved = jobRepo.save(existing);

	    return new ResponseEntity<>(mapToDto(saved), HttpStatus.OK);
	}


	@Transactional
	public void expireJobs() {
		LocalDateTime now = LocalDateTime.now();
		List<JobsEntity> expired = jobRepo.findExpired(now);
		
		if (!expired.isEmpty()) {
			expired.forEach(job -> job.setStatus(JobStatus.EXPIRED));
			jobRepo.saveAll(expired);
			System.out.println("Expired " + expired.size() + " jobs");
		}
	}

	private JobResponsedto mapToDto(JobsEntity e) {
		return new JobResponsedto(
			e.getJobId(), 
			e.getTitle(), 
			e.getDescription(), 
			e.getLocation(), 
			e.getJobRole(),
			e.getDepartment(), 
			e.getCreatedAt(), 
			e.getExpiryDate(), 
			e.getStatus().name(), 
			e.getAssignedUserIds(),
			e.getVisibility()
		);
	}

	@Transactional
	public String deleteAllJobs() {
		long count = jobRepo.count();
		jobRepo.deleteAll();
		System.out.println("All " + count + " jobs deleted");
		return "Successfully Deleted All " + count + " Jobs";
	}
}
