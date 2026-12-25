package com.kisankhata.service;
import com.kisankhata.entity.Advance;
import com.kisankhata.entity.Payout;
import com.kisankhata.entity.PayCycle;
import com.kisankhata.entity.PayCycleStatus;
import com.kisankhata.entity.PaymentMode;
import com.kisankhata.entity.Worker;
import com.kisankhata.entity.WorkLog;
import com.kisankhata.repository.AdvanceRepository;
import com.kisankhata.repository.PayoutRepository;
import com.kisankhata.repository.PayCycleRepository;
import com.kisankhata.repository.WorkerRepository;
import com.kisankhata.repository.WorkLogRepository;

import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PayoutService {

	private static final BigDecimal ZERO_MONEY = new BigDecimal("0.00");

	private final WorkerRepository workerRepository;
	private final WorkLogRepository workLogRepository;
	private final AdvanceRepository advanceRepository;
	private final PayoutRepository payoutRepository;
	private final AdvanceRecoveryCalculator advanceRecoveryCalculator;
	private final NotificationService notificationService;
	private final PayCycleRepository payCycleRepository;

	@Autowired
	public PayoutService(
			WorkerRepository workerRepository,
			WorkLogRepository workLogRepository,
			AdvanceRepository advanceRepository,
			PayoutRepository payoutRepository,
			AdvanceRecoveryCalculator advanceRecoveryCalculator,
			NotificationService notificationService,
			PayCycleRepository payCycleRepository) {
		this.workerRepository = workerRepository;
		this.workLogRepository = workLogRepository;
		this.advanceRepository = advanceRepository;
		this.payoutRepository = payoutRepository;
		this.advanceRecoveryCalculator = advanceRecoveryCalculator;
		this.notificationService = notificationService;
		this.payCycleRepository = payCycleRepository;
	}

	public PayoutService(
			WorkerRepository workerRepository,
			WorkLogRepository workLogRepository,
			AdvanceRepository advanceRepository,
			PayoutRepository payoutRepository,
			AdvanceRecoveryCalculator advanceRecoveryCalculator,
			NotificationService notificationService) {
		this(workerRepository, workLogRepository, advanceRepository, payoutRepository,
				advanceRecoveryCalculator, notificationService, null);
	}

	@Transactional
	public Payout settle(
			Long workerId,
			LocalDate periodStart,
			LocalDate periodEnd,
			LocalDate paidDate) {
		return settle(workerId, periodStart, periodEnd, paidDate, PaymentMode.CASH);
	}

	@Transactional
	public Payout settle(
			Long workerId,
			LocalDate periodStart,
			LocalDate periodEnd,
			LocalDate paidDate,
			PaymentMode paymentMode) {
		return settleInternal(workerId, periodStart, periodEnd, paidDate, paymentMode, null);
	}

	@Transactional
	public Payout settleForCycle(Long cycleId, Long workerId, PaymentMode paymentMode) {
		if (payCycleRepository == null) {
			throw new IllegalStateException("Pay cycle support is not configured");
		}
		PayCycle cycle = payCycleRepository.findById(cycleId)
				.orElseThrow(() -> new EntityNotFoundException("Pay cycle not found: " + cycleId));
		if (cycle.getStatus() != PayCycleStatus.OPEN) {
			throw new IllegalStateException("Cannot settle payouts for a closed pay cycle");
		}
		return settleInternal(workerId, cycle.getPeriodStart(), cycle.getPeriodEnd(),
				LocalDate.now(), paymentMode, cycle);
	}

	private Payout settleInternal(
			Long workerId,
			LocalDate periodStart,
			LocalDate periodEnd,
			LocalDate paidDate,
			PaymentMode paymentMode,
			PayCycle cycle) {
		requireWorkerId(workerId);
		validatePeriod(periodStart, periodEnd, paidDate);
		PaymentMode actualPaymentMode = paymentMode == null ? PaymentMode.CASH : paymentMode;

		Worker worker = workerRepository.findByIdForUpdate(workerId)
				.orElseThrow(() -> new EntityNotFoundException("Worker not found: " + workerId));

		List<WorkLog> unpaidWorkLogs =
				workLogRepository.findUnpaidForUpdate(workerId, periodStart, periodEnd);
		if (unpaidWorkLogs.isEmpty()) {
			throw new IllegalArgumentException("No unpaid work logs found for the requested period");
		}

		BigDecimal grossPay = sum(unpaidWorkLogs, WorkLog::getGrossPay);
		BigDecimal workLogDeductions = sum(unpaidWorkLogs, WorkLog::getDeduction);
		BigDecimal netWages = sum(unpaidWorkLogs, WorkLog::getNetPay);
		List<Advance> outstandingAdvances =
				advanceRepository.findByWorker_IdAndOutstandingBalanceGreaterThanOrderByGrantedDateAscIdAsc(
						workerId, BigDecimal.ZERO);
		BigDecimal advanceRecovery =
				advanceRecoveryCalculator.recover(netWages, outstandingAdvances);

		advanceRepository.saveAll(outstandingAdvances);
		Payout payout = new Payout(
				worker,
				periodStart,
				periodEnd,
				paidDate,
				grossPay,
				workLogDeductions,
				netWages,
				advanceRecovery,
				unpaidWorkLogs,
				cycle,
				actualPaymentMode);
		Payout savedPayout = payoutRepository.save(payout);
		notificationService.notifyWorker(
				workerId,
				"Payout recorded",
				"Your net payout of " + savedPayout.getNetPaid().toPlainString()
						+ " was recorded for " + periodStart + " to " + periodEnd + ".");
		return savedPayout;
	}

	@Transactional(readOnly = true)
	public List<Payout> list(Long workerId) {
		if (workerId == null) {
			return payoutRepository.findAllByOrderByPaidDateDesc();
		}
		requireWorkerId(workerId);
		if (!workerRepository.existsById(workerId)) {
			throw new EntityNotFoundException("Worker not found: " + workerId);
		}
		return payoutRepository.findAllByWorker_IdOrderByPaidDateDesc(workerId);
	}

	private void validatePeriod(LocalDate periodStart, LocalDate periodEnd, LocalDate paidDate) {
		if (periodStart == null || periodEnd == null || paidDate == null) {
			throw new IllegalArgumentException("periodStart, periodEnd, and paidDate are required");
		}
		if (periodStart.isAfter(periodEnd)) {
			throw new IllegalArgumentException("periodStart cannot be after periodEnd");
		}
		if (periodEnd.isAfter(paidDate)) {
			throw new IllegalArgumentException("periodEnd cannot be after paidDate");
		}
		if (paidDate.isAfter(LocalDate.now())) {
			throw new IllegalArgumentException("paidDate cannot be in the future");
		}
	}

	private void requireWorkerId(Long workerId) {
		if (workerId == null || workerId <= 0) {
			throw new IllegalArgumentException("workerId must be greater than zero");
		}
	}

	private BigDecimal sum(List<WorkLog> workLogs, MoneyValue value) {
		return workLogs.stream()
				.map(value::from)
				.reduce(ZERO_MONEY, BigDecimal::add);
	}

	@FunctionalInterface
	private interface MoneyValue {
		BigDecimal from(WorkLog workLog);
	}
}
