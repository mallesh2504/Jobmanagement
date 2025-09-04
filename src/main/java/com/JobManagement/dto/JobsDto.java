package com.JobManagement.dto;

import java.time.LocalDateTime;

import com.JobManagement.entity.Visibility;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JobsDto {
	private Long jobId;
	private String title;
	private String description;
	private String jobRole;
	private String location;
	private String department;
	private String status;
	private LocalDateTime expiryDate;
	private Visibility visibility;

}