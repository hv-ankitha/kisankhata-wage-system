package com.kisankhata.dto;
import com.kisankhata.entity.Job;


public record JobResponse(
		Long id,
		Long farmId,
		String name,
		String description,
		boolean active) {

	public static JobResponse from(Job job) {
		return new JobResponse(
				job.getId(),
				job.getFarm().getId(),
				job.getName(),
				job.getDescription(),
				job.isActive());
	}
}
