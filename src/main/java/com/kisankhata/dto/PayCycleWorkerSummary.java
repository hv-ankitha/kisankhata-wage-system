package com.kisankhata.dto;

import java.math.BigDecimal;

public record PayCycleWorkerSummary(
		Long workerId,
		String workerName,
		long workLogCount,
		BigDecimal grossPay,
		BigDecimal deductions,
		BigDecimal netPay) {
}
