package com.kisankhata.dto;

import java.math.BigDecimal;

public record WorkerPayrollSummary(
		Long workerId,
		String workerName,
		Long workLogCount,
		BigDecimal grossPay,
		BigDecimal deductions,
		BigDecimal netPay) {
}
