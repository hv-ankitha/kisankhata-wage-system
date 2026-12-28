package com.kisankhata.controller;
import com.kisankhata.dto.PayrollReportResponse;
import com.kisankhata.service.PayrollReportService;
import com.kisankhata.dto.CostReportResponse;
import com.kisankhata.dto.WorkerStatementResponse;
import com.kisankhata.dto.PendingPayoutReportResponse;
import com.kisankhata.dto.OutstandingAdvanceReportResponse;
import com.kisankhata.dto.ProductivityReportResponse;

import java.time.LocalDate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class PayrollReportController {

	private final PayrollReportService payrollReportService;

	public PayrollReportController(PayrollReportService payrollReportService) {
		this.payrollReportService = payrollReportService;
	}

	@GetMapping("/payroll")
	public PayrollReportResponse payroll(
			@RequestParam LocalDate periodStart,
			@RequestParam LocalDate periodEnd,
			@RequestParam(required = false) Long farmId) {
		return PayrollReportResponse.from(
				periodStart,
				periodEnd,
				payrollReportService.byWorker(periodStart, periodEnd, farmId));
	}

	@GetMapping("/costs")
	public CostReportResponse costs(
			@RequestParam String dimension,
			@RequestParam LocalDate periodStart,
			@RequestParam LocalDate periodEnd) {
		return payrollReportService.costs(dimension, periodStart, periodEnd);
	}

	@GetMapping("/productivity")
	public ProductivityReportResponse productivity(
			@RequestParam String dimension,
			@RequestParam LocalDate periodStart,
			@RequestParam LocalDate periodEnd) {
		return payrollReportService.productivity(dimension, periodStart, periodEnd);
	}

	@GetMapping("/worker-statement")
	public WorkerStatementResponse workerStatement(
			@RequestParam Long workerId,
			@RequestParam LocalDate periodStart,
			@RequestParam LocalDate periodEnd) {
		return payrollReportService.workerStatement(workerId, periodStart, periodEnd);
	}

	@GetMapping("/pending-payouts")
	public PendingPayoutReportResponse pendingPayouts(
			@RequestParam LocalDate periodStart,
			@RequestParam LocalDate periodEnd) {
		return payrollReportService.pendingPayouts(periodStart, periodEnd);
	}

	@GetMapping("/outstanding-advances")
	public OutstandingAdvanceReportResponse outstandingAdvances() {
		return payrollReportService.outstandingAdvances();
	}
}
