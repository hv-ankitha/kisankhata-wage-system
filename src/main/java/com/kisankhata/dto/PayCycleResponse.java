package com.kisankhata.dto;

import com.kisankhata.entity.PayCycle;
import java.time.LocalDate;

public record PayCycleResponse(
		Long id,
		String name,
		String type,
		LocalDate periodStart,
		LocalDate periodEnd,
		String status) {

	public static PayCycleResponse from(PayCycle cycle) {
		return new PayCycleResponse(cycle.getId(), cycle.getName(), cycle.getType().name(),
				cycle.getPeriodStart(), cycle.getPeriodEnd(), cycle.getStatus().name());
	}
}
