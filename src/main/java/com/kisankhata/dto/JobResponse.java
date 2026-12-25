package com.kisankhata.dto;
import com.kisankhata.entity.Job;
import java.math.BigDecimal;


public record JobResponse(
		Long id,
		Long farmId,
		String name,
		String description,
		boolean active,
		String payType,
		BigDecimal ratePerUnit,
		boolean hazardous,
		BigDecimal hazardAllowance) {

	public static JobResponse from(Job job) {
		return new JobResponse(
				job.getId(),
				job.getFarm().getId(),
				job.getName(),
				job.getDescription(),
				job.isActive(),
				job.getPayType().name(),
				job.getRatePerUnit(),
				job.isHazardous(),
				job.getHazardAllowance());
	}
}
