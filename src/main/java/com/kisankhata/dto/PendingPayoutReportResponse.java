package com.kisankhata.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PendingPayoutReportResponse(
		LocalDate periodStart,
		LocalDate periodEnd,
		long unpaidWorkLogCount,
		BigDecimal grossPay,
		BigDecimal deductions,
		BigDecimal netPay,
		List<PayCycleWorkerSummary> workers) {
}
