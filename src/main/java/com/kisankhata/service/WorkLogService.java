package com.kisankhata.service;
import com.kisankhata.entity.Field;
import com.kisankhata.entity.Job;
import com.kisankhata.entity.PayType;
import com.kisankhata.entity.PayCycle;
import com.kisankhata.entity.PayCycleStatus;
import com.kisankhata.entity.WageBreakdown;
import com.kisankhata.entity.Worker;
import com.kisankhata.entity.WorkLog;
import com.kisankhata.repository.FieldRepository;
import com.kisankhata.repository.JobRepository;
import com.kisankhata.repository.PayoutRepository;
import com.kisankhata.repository.PayCycleRepository;
import com.kisankhata.repository.WorkerRepository;
import com.kisankhata.repository.WorkLogRepository;
import com.kisankhata.repository.WageRateFloorRepository;

import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.HashSet;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkLogService {

	private final WorkerRepository workerRepository;
	private final WorkLogRepository workLogRepository;
	private final FieldRepository fieldRepository;
	private final JobRepository jobRepository;
	private final WageCalculator wageCalculator;
	private final PayoutRepository payoutRepository;
	private final PayCycleRepository payCycleRepository;
	private final WageRateFloorRepository wageRateFloorRepository;

	@Autowired
	public WorkLogService(
			WorkerRepository workerRepository,
			WorkLogRepository workLogRepository,
			FieldRepository fieldRepository,
			JobRepository jobRepository,
			WageCalculator wageCalculator,
			PayoutRepository payoutRepository,
			PayCycleRepository payCycleRepository,
			WageRateFloorRepository wageRateFloorRepository) {
		this.workerRepository = workerRepository;
		this.workLogRepository = workLogRepository;
		this.fieldRepository = fieldRepository;
		this.jobRepository = jobRepository;
		this.wageCalculator = wageCalculator;
		this.payoutRepository = payoutRepository;
		this.payCycleRepository = payCycleRepository;
		this.wageRateFloorRepository = wageRateFloorRepository;
	}

	public WorkLogService(
			WorkerRepository workerRepository,
			WorkLogRepository workLogRepository,
			FieldRepository fieldRepository,
			JobRepository jobRepository,
			WageCalculator wageCalculator,
			PayoutRepository payoutRepository,
			PayCycleRepository payCycleRepository) {
		this(workerRepository, workLogRepository, fieldRepository, jobRepository, wageCalculator,
				payoutRepository, payCycleRepository, null);
	}

	public WorkLogService(
			WorkerRepository workerRepository,
			WorkLogRepository workLogRepository,
			FieldRepository fieldRepository,
			JobRepository jobRepository,
			WageCalculator wageCalculator,
			PayoutRepository payoutRepository) {
		this(workerRepository, workLogRepository, fieldRepository, jobRepository, wageCalculator,
				payoutRepository, null, null);
	}

	public WorkLogService(
			WorkerRepository workerRepository,
			WorkLogRepository workLogRepository,
			FieldRepository fieldRepository,
			JobRepository jobRepository,
			WageCalculator wageCalculator) {
		this(workerRepository, workLogRepository, fieldRepository, jobRepository, wageCalculator, null, null, null);
	}

	@Transactional
	public WorkLog record(
			Long workerId,
			Long fieldId,
			Long jobId,
			LocalDate workDate,
			PayType payType,
			BigDecimal quantity,
			BigDecimal ratePerUnit,
			BigDecimal overtimeHours,
			BigDecimal overtimeRate,
			BigDecimal allowance,
			BigDecimal deduction,
			String notes) {
		return record(workerId, fieldId, jobId, workDate, payType, quantity, ratePerUnit,
				overtimeHours, overtimeRate, allowance, deduction, notes, null);
	}

	@Transactional
	public WorkLog record(
			Long workerId,
			Long fieldId,
			Long jobId,
			LocalDate workDate,
			PayType payType,
			BigDecimal quantity,
			BigDecimal ratePerUnit,
			BigDecimal overtimeHours,
			BigDecimal overtimeRate,
			BigDecimal allowance,
			BigDecimal deduction,
			String notes,
			String deductionReason) {
		WorkLogDraft draft = resolveDraft(workerId, fieldId, jobId, workDate, payType, quantity,
				ratePerUnit, overtimeHours, overtimeRate, allowance, deduction, notes, deductionReason, null, false);
		WorkLog workLog = new WorkLog(draft.worker(), draft.field(), draft.job(), workDate,
				draft.payType(), quantity, draft.ratePerUnit(), draft.overtimeHours(), draft.overtimeRate(),
				draft.allowance(), draft.deduction(), draft.breakdown(), draft.notes(), draft.deductionReason());
		return workLogRepository.save(workLog);
	}

	@Transactional
	public List<WorkLog> recordContract(
			List<Long> workerIds,
			Long fieldId,
			Long jobId,
			LocalDate workDate,
			BigDecimal totalAmount,
			String notes) {
		if (workerIds == null || workerIds.isEmpty() || new HashSet<>(workerIds).size() != workerIds.size()) {
			throw new IllegalArgumentException("Select one or more distinct workers for the contract task");
		}
		if (jobId == null || jobId <= 0) {
			throw new IllegalArgumentException("A contract job must be selected");
		}
		if (totalAmount == null || totalAmount.signum() <= 0) {
			throw new IllegalArgumentException("totalAmount must be greater than zero");
		}
		BigDecimal amount = totalAmount.setScale(2, RoundingMode.HALF_UP);
		BigDecimal commonShare = amount.divide(BigDecimal.valueOf(workerIds.size()), 2, RoundingMode.DOWN);
		if (commonShare.signum() <= 0) {
			throw new IllegalArgumentException("totalAmount must provide at least 0.01 for each worker");
		}
		BigDecimal remainder = amount.subtract(commonShare.multiply(BigDecimal.valueOf(workerIds.size())));
		String contractGroupId = UUID.randomUUID().toString();
		java.util.ArrayList<WorkLog> entries = new java.util.ArrayList<>();
		for (int index = 0; index < workerIds.size(); index++) {
			BigDecimal share = index == 0 ? commonShare.add(remainder) : commonShare;
			WorkLogDraft draft = resolveDraft(workerIds.get(index), fieldId, jobId, workDate,
					PayType.CONTRACT, BigDecimal.ONE, share, BigDecimal.ZERO, BigDecimal.ZERO,
					BigDecimal.ZERO, BigDecimal.ZERO, notes, null, null, true);
			entries.add(workLogRepository.save(new WorkLog(
					draft.worker(), draft.field(), draft.job(), workDate, draft.payType(),
					BigDecimal.ONE, draft.ratePerUnit(), draft.overtimeHours(), draft.overtimeRate(),
					draft.allowance(), draft.deduction(), draft.breakdown(), draft.notes(),
					draft.deductionReason(), contractGroupId)));
		}
		return List.copyOf(entries);
	}

	@Transactional
	public WorkLog update(
			Long workLogId,
			Long workerId,
			Long fieldId,
			Long jobId,
			LocalDate workDate,
			PayType payType,
			BigDecimal quantity,
			BigDecimal ratePerUnit,
			BigDecimal overtimeHours,
			BigDecimal overtimeRate,
			BigDecimal allowance,
			BigDecimal deduction,
			String notes,
			String deductionReason) {
		if (workLogId == null || workLogId <= 0) {
			throw new IllegalArgumentException("workLogId must be greater than zero");
		}
		WorkLog workLog = workLogRepository.findByIdForUpdate(workLogId)
				.orElseThrow(() -> new EntityNotFoundException("Work log not found: " + workLogId));
		ensureUnpaid(workLogId);
		ensurePeriodOpen(workLog.getWorkDate());
		WorkLogDraft draft = resolveDraft(workerId, fieldId, jobId, workDate, payType, quantity,
				ratePerUnit, overtimeHours, overtimeRate, allowance, deduction, notes, deductionReason, workLogId, false);
		workLog.update(draft.worker(), draft.field(), draft.job(), workDate, draft.payType(),
				quantity, draft.ratePerUnit(), draft.overtimeHours(), draft.overtimeRate(),
				draft.allowance(), draft.deduction(), draft.breakdown(), draft.notes(), draft.deductionReason());
		return workLog;
	}

	@Transactional
	public void cancel(Long workLogId) {
		if (workLogId == null || workLogId <= 0) {
			throw new IllegalArgumentException("workLogId must be greater than zero");
		}
		WorkLog workLog = workLogRepository.findByIdForUpdate(workLogId)
				.orElseThrow(() -> new EntityNotFoundException("Work log not found: " + workLogId));
		ensureUnpaid(workLogId);
		ensurePeriodOpen(workLog.getWorkDate());
		workLogRepository.deleteById(workLogId);
	}

	@Transactional(readOnly = true)
	public List<WorkLog> list(Long workerId) {
		if (workerId == null) {
			return workLogRepository.findAll();
		}
		requireWorkerId(workerId);
		if (!workerRepository.existsById(workerId)) {
			throw new EntityNotFoundException("Worker not found: " + workerId);
		}
		return workLogRepository.findAllByWorker_IdOrderByWorkDateDesc(workerId);
	}

	@Transactional(readOnly = true)
	public List<WorkLog> search(
			Long workerId,
			Long fieldId,
			Long jobId,
			LocalDate workDate,
			LocalDate periodStart,
			LocalDate periodEnd) {
		if (periodStart != null && periodEnd != null && periodStart.isAfter(periodEnd)) {
			throw new IllegalArgumentException("periodStart cannot be after periodEnd");
		}
		if (workerId != null) {
			requireWorkerId(workerId);
		}
		if (fieldId != null && fieldId <= 0 || jobId != null && jobId <= 0) {
			throw new IllegalArgumentException("fieldId and jobId must be greater than zero");
		}
		return workLogRepository.search(workerId, fieldId, jobId, workDate, periodStart, periodEnd);
	}

	private WorkLogDraft resolveDraft(
			Long workerId,
			Long fieldId,
			Long jobId,
			LocalDate workDate,
			PayType payType,
			BigDecimal quantity,
			BigDecimal ratePerUnit,
			BigDecimal overtimeHours,
			BigDecimal overtimeRate,
			BigDecimal allowance,
			BigDecimal deduction,
			String notes,
			String deductionReason,
			Long ignoreWorkLogId,
			boolean contractRateOverride) {
		requireWorkerId(workerId);
		if (workDate == null || workDate.isAfter(LocalDate.now())) {
			throw new IllegalArgumentException("workDate must be today or earlier");
		}
		ensurePeriodOpen(workDate);
		if (notes != null && notes.length() > 500) {
			throw new IllegalArgumentException("notes cannot exceed 500 characters");
		}
		if (deductionReason != null && deductionReason.length() > 200) {
			throw new IllegalArgumentException("deductionReason cannot exceed 200 characters");
		}
		BigDecimal actualDeduction = deduction == null ? BigDecimal.ZERO : deduction;
		if (actualDeduction.signum() > 0 && (deductionReason == null || deductionReason.isBlank())) {
			throw new IllegalArgumentException("deductionReason is required when a deduction is entered");
		}

		Worker worker = workerRepository.findByIdForUpdate(workerId)
				.orElseThrow(() -> new EntityNotFoundException("Worker not found: " + workerId));
		if (!worker.isActive()) {
			throw new IllegalArgumentException("Cannot record work for an inactive worker");
		}

		Field field = null;
		if (fieldId != null) {
			if (fieldId <= 0) {
				throw new IllegalArgumentException("fieldId must be greater than zero");
			}
			field = fieldRepository.findById(fieldId)
					.orElseThrow(() -> new EntityNotFoundException("Field not found: " + fieldId));
		}

		Job job = null;
		if (jobId != null) {
			if (jobId <= 0) {
				throw new IllegalArgumentException("jobId must be greater than zero");
			}
			job = jobRepository.findById(jobId)
					.orElseThrow(() -> new EntityNotFoundException("Job not found: " + jobId));
			if (!job.isActive()) {
				throw new IllegalArgumentException("Cannot record work against an inactive job");
			}
			if (contractRateOverride && job.getPayType() != PayType.CONTRACT) {
				throw new IllegalArgumentException("The selected job must use CONTRACT pay");
			}
			if (field != null && !Objects.equals(job.getFarm().getId(), field.getFarm().getId())) {
				throw new IllegalArgumentException("Job and field must belong to the same farm");
			}
		}

		PayType actualPayType = payType == null ? worker.getDefaultPayType() : payType;
		BigDecimal actualRate = ratePerUnit == null ? worker.getDefaultRate() : ratePerUnit;
		BigDecimal actualAllowance = allowance == null ? BigDecimal.ZERO : allowance;
		if (job != null) {
			actualPayType = job.getPayType();
			if (job.getPayType() == PayType.CONTRACT && !contractRateOverride) {
				throw new IllegalArgumentException("Contract jobs must be recorded with a shared contract task");
			}
			if (!contractRateOverride && job.getRatePerUnit().signum() > 0) {
				actualRate = job.getRatePerUnit();
			}
			if (job.isHazardous()) {
				actualAllowance = actualAllowance.add(job.getHazardAllowance());
			}
		}
		if (actualPayType == null) {
			throw new IllegalArgumentException("payType is required");
		}
		if (actualRate == null) {
			throw new IllegalArgumentException("ratePerUnit is required");
		}
		if (actualPayType == PayType.CONTRACT && !contractRateOverride) {
			throw new IllegalArgumentException("Contract wages must be divided across selected workers");
		}
		if (wageRateFloorRepository != null) {
			PayType floorPayType = actualPayType;
			BigDecimal floor = wageRateFloorRepository.findById(floorPayType)
					.orElseThrow(() -> new EntityNotFoundException(
							"Minimum rate is not configured for " + floorPayType))
					.getMinimumRate();
			if (actualRate.compareTo(floor) < 0) {
				throw new IllegalArgumentException(
						"ratePerUnit cannot be below the configured " + actualPayType + " minimum of " + floor);
			}
		}
		if (workLogRepository.existsDuplicateEntry(
				workerId, fieldId, jobId, workDate, ignoreWorkLogId)) {
			throw new IllegalArgumentException(
					"This worker already has a work entry for the same date, field and job");
		}

		BigDecimal actualOvertimeHours = overtimeHours == null ? BigDecimal.ZERO : overtimeHours;
		BigDecimal actualOvertimeRate = overtimeRate == null ? BigDecimal.ZERO : overtimeRate;
		WageBreakdown breakdown;
		if (actualPayType == PayType.HOURLY) {
			WageCalculator.HourlyCalculation hourlyCalculation = wageCalculator.calculateHourly(
					quantity, actualRate, actualAllowance, actualDeduction);
			actualOvertimeHours = hourlyCalculation.overtimeHours();
			actualOvertimeRate = hourlyCalculation.overtimeRate();
			breakdown = hourlyCalculation.breakdown();
		} else {
			breakdown = wageCalculator.calculate(quantity, actualRate,
					actualOvertimeHours, actualOvertimeRate, actualAllowance, actualDeduction);
		}
		return new WorkLogDraft(worker, field, job, actualPayType, actualRate,
				actualOvertimeHours, actualOvertimeRate, actualAllowance, actualDeduction,
				breakdown, notes, deductionReason == null || deductionReason.isBlank() ? null : deductionReason.trim());
	}

	private void ensureUnpaid(Long workLogId) {
		if (payoutRepository != null && payoutRepository.existsByWorkLogs_Id(workLogId)) {
			throw new IllegalStateException("A work log included in a payout cannot be changed or cancelled");
		}
	}

	private void ensurePeriodOpen(LocalDate workDate) {
		if (payCycleRepository == null) {
			return;
		}
		for (PayCycle cycle : payCycleRepository.findCoveringDateForUpdate(workDate)) {
			if (cycle.getStatus() == PayCycleStatus.CLOSED) {
				throw new IllegalStateException("Work in a closed pay cycle cannot be changed");
			}
		}
	}

	private record WorkLogDraft(
			Worker worker,
			Field field,
			Job job,
			PayType payType,
			BigDecimal ratePerUnit,
			BigDecimal overtimeHours,
			BigDecimal overtimeRate,
			BigDecimal allowance,
			BigDecimal deduction,
			WageBreakdown breakdown,
			String notes,
			String deductionReason) {
	}

	private void requireWorkerId(Long workerId) {
		if (workerId == null || workerId <= 0) {
			throw new IllegalArgumentException("workerId must be greater than zero");
		}
	}
}
