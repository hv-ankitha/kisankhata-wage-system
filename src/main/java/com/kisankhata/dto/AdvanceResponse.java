package com.kisankhata.dto;
import com.kisankhata.entity.Advance;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AdvanceResponse(
		Long id,
		Long workerId,
		LocalDate grantedDate,
		BigDecimal amount,
		BigDecimal outstandingBalance,
		String notes,
		String status,
		String decisionNote) {

	public static AdvanceResponse from(Advance advance) {
		return new AdvanceResponse(
				advance.getId(),
				advance.getWorker().getId(),
				advance.getGrantedDate(),
				advance.getAmount(),
				advance.getOutstandingBalance(),
				advance.getNotes(),
				advance.getStatus().name(),
				advance.getDecisionNote());
	}
}
