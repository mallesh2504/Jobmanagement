package com.JobManagement.entity;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "jobs", indexes = { @Index(name = "idx_status_archived", columnList = "status, archived"),
		@Index(name = "idx_visibility_archived", columnList = "visibility, archived"),
		@Index(name = "idx_expiry_date", columnList = "expiryDate"),
		@Index(name = "idx_assigned_user", columnList = "assignedToUserId") })
public class JobsEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long jobId;

	private String title;

	@Column(length = 2000)
	private String description;

	private String jobRole;

	private String location;

	private String department;

	@Enumerated(EnumType.STRING)
	@Column(length = 20)
	private JobStatus status = JobStatus.ACTIVE;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	@Column(nullable = false)
	private LocalDateTime expiryDate;

	@ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "job_assigned_users", joinColumns = @JoinColumn(name = "job_id"))
    @Column(name = "user_id")
    private Set<Long> assignedUserIds = new HashSet<>();
	

	@Column(nullable = false)
	private boolean archived = false;

	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	private Visibility visibility = Visibility.INTERNAL;

	@PrePersist
	protected void onCreate() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
		if (status == null) {
			status = JobStatus.ACTIVE;
		}
		if (visibility == null) {
			visibility = Visibility.PUBLIC;
		}
	}
}