package com.kisankhata.service;
import com.kisankhata.dto.WorkerPayrollSummary;
import com.kisankhata.dto.WorkerPayrollTotals;
import com.kisankhata.entity.Farm;
import com.kisankhata.repository.FarmRepository;
import com.kisankhata.repository.WorkLogRepository;

import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PayrollReportService {

	private final WorkLogRepository workLogRepository;
	private final FarmRepository farmRepository;

	public PayrollReportService(WorkLogRepository workLogRepository, FarmRepository farmRepository) {
		this.workLogRepository = workLogRepository;
		this.farmRepository = farmRepository;
	}

	@Transactional(readOnly = true)
	public List<WorkerPayrollSummary> byWorker(
			LocalDate periodStart,
			LocalDate periodEnd,
			Long farmId) {
		if (periodStart == null || periodEnd == null) {
			throw new IllegalArgumentException("periodStart and periodEnd are required");
		}
		if (periodStart.isAfter(periodEnd)) {
			throw new IllegalArgumentException("periodStart cannot be after periodEnd");
		}
		if (farmId != null) {
			if (farmId <= 0) {
				throw new IllegalArgumentException("farmId must be greater than zero");
			}
			if (!farmRepository.existsById(farmId)) {
				throw new EntityNotFoundException("Farm not found: " + farmId);
			}
		}
		List<WorkerPayrollTotals> totals =
				workLogRepository.summarizePayrollByWorker(periodStart, periodEnd, farmId);
		return totals.stream()
				.map(total -> new WorkerPayrollSummary(
						total.getWorkerId(),
						total.getWorkerName(),
						total.getWorkLogCount(),
						total.getGrossPay(),
						total.getDeductions(),
						total.getNetPay()))
				.toList();
	}
}
