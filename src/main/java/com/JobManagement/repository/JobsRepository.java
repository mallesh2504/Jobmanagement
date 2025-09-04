package com.JobManagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.JobManagement.entity.JobsEntity;
import com.JobManagement.entity.JobStatus;
import com.JobManagement.entity.Visibility;

@Repository
public interface JobsRepository extends JpaRepository<JobsEntity, Long> {
	List<JobsEntity> findByStatusAndArchivedFalse(JobStatus status);

	List<JobsEntity> findByArchivedFalse();

	List<JobsEntity> findByVisibilityAndArchivedFalse(Visibility visibility);

	@Query("select j from JobsEntity j where j.expiryDate <= :now and j.archived = false and j.status <> 'EXPIRED'")
	List<JobsEntity> findExpired(@Param("now") java.time.LocalDateTime now);

	Optional<JobsEntity> findByJobIdAndArchivedFalse(Long jobId);

	@Modifying
	@Query("update JobsEntity j set j.status = :status where j.jobId = :jobId")
	void updateStatus(@Param("jobId") Long jobId, @Param("status") JobStatus status);
}
