package com.kisankhata.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ContractWorkLogRequest(
		List<Long> workerIds,
		Long fieldId,
		Long jobId,
		LocalDate workDate,
		BigDecimal totalAmount,
		String notes) {
}
