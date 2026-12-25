package com.kisankhata.service;

import com.kisankhata.dto.PayCycleResponse;
import com.kisankhata.dto.PayCycleSummaryResponse;
import com.kisankhata.dto.PayCycleWorkerSummary;
import com.kisankhata.entity.PayCycle;
import com.kisankhata.entity.PayCycleType;
import com.kisankhata.entity.UserAccount;
import com.kisankhata.entity.WorkLog;
import com.kisankhata.repository.PayCycleRepository;
import com.kisankhata.repository.PayoutRepository;
import com.kisankhata.repository.UserAccountRepository;
import com.kisankhata.repository.WorkLogRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PayCycleService {

	private final PayCycleRepository payCycleRepository;
	private final UserAccountRepository userAccountRepository;
	private final WorkLogRepository workLogRepository;
	private final PayoutRepository payoutRepository;

	public PayCycleService(
			PayCycleRepository payCycleRepository,
			UserAccountRepository userAccountRepository,
			WorkLogRepository workLogRepository,
			PayoutRepository payoutRepository) {
		this.payCycleRepository = payCycleRepository;
		this.userAccountRepository = userAccountRepository;
		this.workLogRepository = workLogRepository;
		this.payoutRepository = payoutRepository;
	}

	@Transactional
	public PayCycle create(
			String name,
			PayCycleType type,
			LocalDate periodStart,
			LocalDate periodEnd,
			Long actorUserId) {
		String normalizedName = requireText(name, "name");
		if (normalizedName.length() > 120 || type == null || periodStart == null || periodEnd == null) {
			throw new IllegalArgumentException("name, type, periodStart and periodEnd are required");
		}
		if (periodStart.isAfter(periodEnd) || periodStart.isAfter(LocalDate.now())) {
			throw new IllegalArgumentException("Pay cycle dates are invalid");
		}
		long days = ChronoUnit.DAYS.between(periodStart, periodEnd) + 1;
		if (type == PayCycleType.DAILY && days != 1) {
			throw new IllegalArgumentException("A daily pay cycle must contain exactly one day");
		}
		if (type == PayCycleType.WEEKLY && days != 7) {
			throw new IllegalArgumentException("A weekly pay cycle must contain exactly seven days");
		}
		if (payCycleRepository.existsByPeriodStartLessThanEqualAndPeriodEndGreaterThanEqual(
				periodEnd, periodStart)) {
			throw new IllegalArgumentException("A pay cycle already overlaps these dates");
		}
		UserAccount actor = userAccountRepository.findById(actorUserId)
				.orElseThrow(() -> new EntityNotFoundException("Creating user not found"));
		return payCycleRepository.save(new PayCycle(normalizedName, type, periodStart, periodEnd, actor));
	}

	@Transactional(readOnly = true)
	public List<PayCycle> list() {
		return payCycleRepository.findAllByOrderByPeriodStartDescIdDesc();
	}

	@Transactional(readOnly = true)
	public PayCycleSummaryResponse summary(Long cycleId) {
		PayCycle cycle = findCycle(cycleId);
		List<WorkLog> workLogs = workLogRepository.search(null, null, null, null,
				cycle.getPeriodStart(), cycle.getPeriodEnd());
		Map<Long, List<WorkLog>> unpaidByWorker = workLogs.stream()
				.filter(log -> !payoutRepository.existsByWorkLogs_Id(log.getId()))
				.collect(Collectors.groupingBy(log -> log.getWorker().getId()));
		List<PayCycleWorkerSummary> workers = unpaidByWorker.values().stream()
				.map(logs -> new PayCycleWorkerSummary(
						logs.get(0).getWorker().getId(),
						logs.get(0).getWorker().getFullName(),
						logs.size(),
						sum(logs, WorkLog::getGrossPay),
						sum(logs, WorkLog::getDeduction),
						sum(logs, WorkLog::getNetPay)))
				.sorted(Comparator.comparing(PayCycleWorkerSummary::workerName))
				.toList();
		long unpaidCount = workers.stream().mapToLong(PayCycleWorkerSummary::workLogCount).sum();
		return new PayCycleSummaryResponse(PayCycleResponse.from(cycle), workers, unpaidCount);
	}

	@Transactional
	public PayCycle close(Long cycleId, Long actorUserId) {
		PayCycle cycle = payCycleRepository.findByIdForUpdate(cycleId)
				.orElseThrow(() -> new EntityNotFoundException("Pay cycle not found: " + cycleId));
		if (cycle.getPeriodEnd().isAfter(LocalDate.now())) {
			throw new IllegalStateException("A pay cycle cannot close before its period ends");
		}
		long unpaidCount = workLogRepository.countUnpaidInPeriod(
				cycle.getPeriodStart(), cycle.getPeriodEnd());
		if (unpaidCount > 0) {
			throw new IllegalStateException("Settle all work logs before closing the pay cycle");
		}
		UserAccount actor = userAccountRepository.findById(actorUserId)
				.orElseThrow(() -> new EntityNotFoundException("Closing user not found"));
		cycle.close(actor);
		return cycle;
	}

	private PayCycle findCycle(Long cycleId) {
		if (cycleId == null || cycleId <= 0) {
			throw new IllegalArgumentException("cycleId must be greater than zero");
		}
		return payCycleRepository.findById(cycleId)
				.orElseThrow(() -> new EntityNotFoundException("Pay cycle not found: " + cycleId));
	}

	private BigDecimal sum(List<WorkLog> workLogs, MoneyValue value) {
		return workLogs.stream().map(value::from).reduce(new BigDecimal("0.00"), BigDecimal::add);
	}

	private String requireText(String value, String fieldName) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(fieldName + " is required");
		}
		return value.trim();
	}

	@FunctionalInterface
	private interface MoneyValue {
		BigDecimal from(WorkLog workLog);
	}
}
