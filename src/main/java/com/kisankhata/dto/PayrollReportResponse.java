package com.kisankhata.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PayrollReportResponse(
		LocalDate periodStart,
		LocalDate periodEnd,
		Long workLogCount,
		BigDecimal grossPay,
		BigDecimal deductions,
		BigDecimal netPay,
		List<WorkerPayrollSummary> workers) {

	public static PayrollReportResponse from(
			LocalDate periodStart,
			LocalDate periodEnd,
			List<WorkerPayrollSummary> workers) {
		Long workLogCount = workers.stream().mapToLong(summary -> summary.workLogCount()).sum();
		BigDecimal grossPay = workers.stream()
				.map(WorkerPayrollSummary::grossPay)
				.reduce(new BigDecimal("0.00"), BigDecimal::add);
		BigDecimal deductions = workers.stream()
				.map(WorkerPayrollSummary::deductions)
				.reduce(new BigDecimal("0.00"), BigDecimal::add);
		BigDecimal netPay = workers.stream()
				.map(WorkerPayrollSummary::netPay)
				.reduce(new BigDecimal("0.00"), BigDecimal::add);
		return new PayrollReportResponse(
				periodStart, periodEnd, workLogCount, grossPay, deductions, netPay, workers);
	}
}
