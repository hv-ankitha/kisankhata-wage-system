package com.kisankhata.controller;
import com.kisankhata.dto.PayrollReportResponse;
import com.kisankhata.service.PayrollReportService;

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
}
