package com.kisankhata.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record WorkerStatementResponse(
		Long workerId,
		String workerName,
		LocalDate periodStart,
		LocalDate periodEnd,
		long workLogCount,
		BigDecimal grossPay,
		BigDecimal deductions,
		BigDecimal netWages,
		BigDecimal paidAmount,
		BigDecimal pendingAmount,
		BigDecimal outstandingAdvances,
		List<WorkLogResponse> workLogs) {
}
