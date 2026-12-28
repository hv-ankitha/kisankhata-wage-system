package com.kisankhata.service;

import com.kisankhata.dto.AdvanceResponse;
import com.kisankhata.dto.CostReportResponse;
import com.kisankhata.dto.CostReportRow;
import com.kisankhata.dto.OutstandingAdvanceReportResponse;
import com.kisankhata.dto.PayCycleWorkerSummary;
import com.kisankhata.dto.PendingPayoutReportResponse;
import com.kisankhata.dto.ProductivityReportResponse;
import com.kisankhata.dto.ProductivityReportRow;
import com.kisankhata.dto.WorkLogResponse;
import com.kisankhata.dto.WorkerPayrollSummary;
import com.kisankhata.dto.WorkerPayrollTotals;
import com.kisankhata.dto.WorkerStatementResponse;
import com.kisankhata.entity.Advance;
import com.kisankhata.entity.WorkLog;
import com.kisankhata.repository.AdvanceRepository;
import com.kisankhata.repository.FarmRepository;
import com.kisankhata.repository.PayoutRepository;
import com.kisankhata.repository.WorkerRepository;
import com.kisankhata.repository.WorkLogRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PayrollReportService {

	private static final BigDecimal ZERO_MONEY = BigDecimal.ZERO.setScale(2);

	private final WorkLogRepository workLogRepository;
	private final FarmRepository farmRepository;
	private final WorkerRepository workerRepository;
	private final AdvanceRepository advanceRepository;
	private final PayoutRepository payoutRepository;

	public PayrollReportService(
			WorkLogRepository workLogRepository,
			FarmRepository farmRepository,
			WorkerRepository workerRepository,
			AdvanceRepository advanceRepository,
			PayoutRepository payoutRepository) {
		this.workLogRepository = workLogRepository;
		this.farmRepository = farmRepository;
		this.workerRepository = workerRepository;
		this.advanceRepository = advanceRepository;
		this.payoutRepository = payoutRepository;
	}

	@Transactional(readOnly = true)
	public List<WorkerPayrollSummary> byWorker(
			LocalDate periodStart,
			LocalDate periodEnd,
			Long farmId) {
		validatePeriod(periodStart, periodEnd);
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

	@Transactional(readOnly = true)
	public CostReportResponse costs(String dimension, LocalDate periodStart, LocalDate periodEnd) {
		validatePeriod(periodStart, periodEnd);
		String grouping = dimension == null ? "" : dimension.trim().toUpperCase(Locale.ROOT);
		if (!List.of("JOB", "FIELD", "CROP").contains(grouping)) {
			throw new IllegalArgumentException("dimension must be JOB, FIELD, or CROP");
		}
		Map<String, CostAccumulator> totals = new HashMap<>();
		for (WorkLog log : workLogRepository.search(null, null, null, null, periodStart, periodEnd)) {
			String key;
			String name;
			switch (grouping) {
				case "JOB" -> {
					key = log.getJob() == null ? "unassigned" : log.getJob().getId().toString();
					name = log.getJob() == null ? "Unassigned job" : log.getJob().getName();
				}
				case "FIELD" -> {
					key = log.getField() == null ? "unassigned" : log.getField().getId().toString();
					name = log.getField() == null ? "Unassigned field" : log.getField().getName();
				}
				default -> {
					String crop = log.getField() == null ? null : log.getField().getCropName();
					key = crop == null || crop.isBlank() ? "unassigned" : crop.trim().toLowerCase(Locale.ROOT);
					name = crop == null || crop.isBlank() ? "Unassigned crop" : crop.trim();
				}
			}
			totals.computeIfAbsent(key, ignored -> new CostAccumulator(key, name)).add(log);
		}
		List<CostReportRow> rows = totals.values().stream()
				.map(CostAccumulator::toRow)
				.sorted(Comparator.comparing(CostReportRow::name))
				.toList();
		return new CostReportResponse(grouping, periodStart, periodEnd, rows);
	}

	@Transactional(readOnly = true)
	public ProductivityReportResponse productivity(
			String dimension,
			LocalDate periodStart,
			LocalDate periodEnd) {
		validatePeriod(periodStart, periodEnd);
		String grouping = dimension == null ? "" : dimension.trim().toUpperCase(Locale.ROOT);
		if (!List.of("WORKER", "JOB", "FIELD", "CROP").contains(grouping)) {
			throw new IllegalArgumentException("dimension must be WORKER, JOB, FIELD, or CROP");
		}
		Map<String, ProductivityAccumulator> totals = new HashMap<>();
		for (WorkLog log : workLogRepository.search(null, null, null, null, periodStart, periodEnd)) {
			String key;
			String name;
			switch (grouping) {
				case "WORKER" -> {
					key = log.getWorker().getId() == null
							? log.getWorker().getFullName()
							: log.getWorker().getId().toString();
					name = log.getWorker().getFullName();
				}
				case "JOB" -> {
					key = log.getJob() == null ? "unassigned" : log.getJob().getId().toString();
					name = log.getJob() == null ? "Unassigned job" : log.getJob().getName();
				}
				case "FIELD" -> {
					key = log.getField() == null ? "unassigned" : log.getField().getId().toString();
					name = log.getField() == null ? "Unassigned field" : log.getField().getName();
				}
				default -> {
					String crop = log.getField() == null ? null : log.getField().getCropName();
					key = crop == null || crop.isBlank() ? "unassigned" : crop.trim().toLowerCase(Locale.ROOT);
					name = crop == null || crop.isBlank() ? "Unassigned crop" : crop.trim();
				}
			}
			totals.computeIfAbsent(key, ignored -> new ProductivityAccumulator(name)).add(log);
		}
		List<ProductivityReportRow> rows = totals.values().stream()
				.map(ProductivityAccumulator::toRow)
				.sorted(Comparator.comparing(ProductivityReportRow::name))
				.toList();
		return new ProductivityReportResponse(grouping, periodStart, periodEnd, rows);
	}

	@Transactional(readOnly = true)
	public WorkerStatementResponse workerStatement(Long workerId, LocalDate periodStart, LocalDate periodEnd) {
		validatePeriod(periodStart, periodEnd);
		if (workerId == null || workerId <= 0) {
			throw new IllegalArgumentException("workerId must be greater than zero");
		}
		var worker = workerRepository.findById(workerId)
				.orElseThrow(() -> new EntityNotFoundException("Worker not found: " + workerId));
		List<WorkLog> workLogs = workLogRepository.search(workerId, null, null, null, periodStart, periodEnd);
		BigDecimal paidAmount = ZERO_MONEY;
		BigDecimal pendingAmount = ZERO_MONEY;
		for (WorkLog log : workLogs) {
			if (payoutRepository.existsByWorkLogs_Id(log.getId())) {
				paidAmount = paidAmount.add(log.getNetPay());
			} else {
				pendingAmount = pendingAmount.add(log.getNetPay());
			}
		}
		BigDecimal outstandingAdvances = advanceRepository
				.findAllByWorker_IdOrderByGrantedDateDesc(workerId).stream()
				.map(Advance::getOutstandingBalance)
				.filter(Objects::nonNull)
				.reduce(ZERO_MONEY, BigDecimal::add);
		return new WorkerStatementResponse(
				workerId, worker.getFullName(), periodStart, periodEnd, workLogs.size(),
				sum(workLogs, WorkLog::getGrossPay), sum(workLogs, WorkLog::getDeduction),
				sum(workLogs, WorkLog::getNetPay), paidAmount, pendingAmount, outstandingAdvances,
				workLogs.stream().map(WorkLogResponse::from).toList());
	}

	@Transactional(readOnly = true)
	public PendingPayoutReportResponse pendingPayouts(LocalDate periodStart, LocalDate periodEnd) {
		validatePeriod(periodStart, periodEnd);
		Map<Long, List<WorkLog>> byWorker = new HashMap<>();
		for (WorkLog log : workLogRepository.search(null, null, null, null, periodStart, periodEnd)) {
			if (!payoutRepository.existsByWorkLogs_Id(log.getId())) {
				byWorker.computeIfAbsent(log.getWorker().getId(), ignored -> new ArrayList<>()).add(log);
			}
		}
		List<PayCycleWorkerSummary> workers = byWorker.values().stream()
				.map(logs -> new PayCycleWorkerSummary(
						logs.get(0).getWorker().getId(),
						logs.get(0).getWorker().getFullName(),
						logs.size(),
						sum(logs, WorkLog::getGrossPay),
						sum(logs, WorkLog::getDeduction),
						sum(logs, WorkLog::getNetPay)))
				.sorted(Comparator.comparing(PayCycleWorkerSummary::workerName))
				.toList();
		return new PendingPayoutReportResponse(
				periodStart,
				periodEnd,
				workers.stream().mapToLong(PayCycleWorkerSummary::workLogCount).sum(),
				workers.stream().map(PayCycleWorkerSummary::grossPay).reduce(ZERO_MONEY, BigDecimal::add),
				workers.stream().map(PayCycleWorkerSummary::deductions).reduce(ZERO_MONEY, BigDecimal::add),
				workers.stream().map(PayCycleWorkerSummary::netPay).reduce(ZERO_MONEY, BigDecimal::add),
				workers);
	}

	@Transactional(readOnly = true)
	public OutstandingAdvanceReportResponse outstandingAdvances() {
		List<Advance> outstanding = advanceRepository.findAll().stream()
				.filter(advance -> advance.getOutstandingBalance() != null
						&& advance.getOutstandingBalance().signum() > 0)
				.toList();
		BigDecimal total = outstanding.stream()
				.map(Advance::getOutstandingBalance)
				.reduce(ZERO_MONEY, BigDecimal::add);
		return new OutstandingAdvanceReportResponse(total,
				outstanding.stream().map(AdvanceResponse::from).toList());
	}

	private void validatePeriod(LocalDate periodStart, LocalDate periodEnd) {
		if (periodStart == null || periodEnd == null) {
			throw new IllegalArgumentException("periodStart and periodEnd are required");
		}
		if (periodStart.isAfter(periodEnd)) {
			throw new IllegalArgumentException("periodStart cannot be after periodEnd");
		}
	}

	private BigDecimal sum(List<WorkLog> logs, MoneyValue value) {
		return logs.stream().map(value::from).reduce(ZERO_MONEY, BigDecimal::add);
	}

	private static final class CostAccumulator {
		private final String key;
		private final String name;
		private long count;
		private BigDecimal gross = ZERO_MONEY;
		private BigDecimal deductions = ZERO_MONEY;
		private BigDecimal net = ZERO_MONEY;

		private CostAccumulator(String key, String name) {
			this.key = key;
			this.name = name;
		}

		private void add(WorkLog log) {
			count++;
			gross = gross.add(log.getGrossPay());
			deductions = deductions.add(log.getDeduction());
			net = net.add(log.getNetPay());
		}

		private CostReportRow toRow() {
			return new CostReportRow(key, name, count, gross, deductions, net);
		}
	}

	private static final class ProductivityAccumulator {
		private final String name;
		private final Set<String> workerKeys = new java.util.HashSet<>();
		private final Set<String> contractGroupIds = new java.util.HashSet<>();
		private long workLogCount;
		private long ungroupedContractTasks;
		private BigDecimal dailyWorkDays = BigDecimal.ZERO.setScale(3);
		private BigDecimal hourlyHours = BigDecimal.ZERO.setScale(3);
		private BigDecimal pieceRateUnits = BigDecimal.ZERO.setScale(3);

		private ProductivityAccumulator(String name) {
			this.name = name;
		}

		private void add(WorkLog log) {
			workLogCount++;
			var worker = log.getWorker();
			workerKeys.add(worker.getId() == null
					? worker.getFullName()
					: worker.getId().toString());
			switch (log.getPayType()) {
				case DAILY -> dailyWorkDays = dailyWorkDays.add(log.getQuantity());
				case HOURLY -> hourlyHours = hourlyHours.add(log.getQuantity());
				case PIECE_RATE -> pieceRateUnits = pieceRateUnits.add(log.getQuantity());
				case CONTRACT -> {
					if (log.getContractGroupId() == null) {
						ungroupedContractTasks++;
					} else {
						contractGroupIds.add(log.getContractGroupId());
					}
				}
			}
		}

		private ProductivityReportRow toRow() {
			return new ProductivityReportRow(
					name,
					workLogCount,
					workerKeys.size(),
					dailyWorkDays,
					hourlyHours,
					pieceRateUnits,
					contractGroupIds.size() + ungroupedContractTasks);
		}
	}

	@FunctionalInterface
	private interface MoneyValue {
		BigDecimal from(WorkLog log);
	}
}
