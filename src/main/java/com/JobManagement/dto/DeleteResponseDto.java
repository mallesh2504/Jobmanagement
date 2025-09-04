package com.JobManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeleteResponseDto {

	private Long jobId;
	private String title;
	private String description;
	private String location;
	private String jobRole;

}