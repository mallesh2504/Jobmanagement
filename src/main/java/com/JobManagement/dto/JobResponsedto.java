package com.JobManagement.dto;

import java.time.LocalDateTime;
import java.util.Set;

import com.JobManagement.entity.Visibility;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JobResponsedto {
	private Long jobId;
	private String title;
	private String description;
	private String location;
	private String jobRole;
	private String department;
	private LocalDateTime createdAt;
	private LocalDateTime expiryDate;
	private String status;
	private Set<Long> assignedUserIds;
	private Visibility visibility;


}