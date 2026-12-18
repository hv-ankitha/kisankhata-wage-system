package com.kisankhata.service;
import com.kisankhata.entity.Farm;
import com.kisankhata.entity.Field;
import com.kisankhata.entity.Job;
import com.kisankhata.entity.PayType;
import com.kisankhata.entity.WageBreakdown;
import com.kisankhata.entity.Worker;
import com.kisankhata.entity.WorkLog;
import com.kisankhata.repository.FieldRepository;
import com.kisankhata.repository.JobRepository;
import com.kisankhata.repository.WorkerRepository;
import com.kisankhata.repository.WorkLogRepository;

import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkLogService {

	private final WorkerRepository workerRepository;
	private final WorkLogRepository workLogRepository;
	private final FieldRepository fieldRepository;
	private final JobRepository jobRepository;
	private final WageCalculator wageCalculator;

	public WorkLogService(
			WorkerRepository workerRepository,
			WorkLogRepository workLogRepository,
			FieldRepository fieldRepository,
			JobRepository jobRepository,
			WageCalculator wageCalculator) {
		this.workerRepository = workerRepository;
		this.workLogRepository = workLogRepository;
		this.fieldRepository = fieldRepository;
		this.jobRepository = jobRepository;
		this.wageCalculator = wageCalculator;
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
		requireWorkerId(workerId);
		if (workDate == null) {
			throw new IllegalArgumentException("workDate is required");
		}
		if (workDate.isAfter(LocalDate.now())) {
			throw new IllegalArgumentException("workDate cannot be in the future");
		}
		if (payType == null) {
			throw new IllegalArgumentException("payType is required");
		}
		if (notes != null && notes.length() > 500) {
			throw new IllegalArgumentException("notes cannot exceed 500 characters");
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
			if (field != null && !Objects.equals(job.getFarm().getId(), field.getFarm().getId())) {
				throw new IllegalArgumentException("Job and field must belong to the same farm");
			}
		}

		WageBreakdown breakdown = wageCalculator.calculate(
				quantity, ratePerUnit, overtimeHours, overtimeRate, allowance, deduction);
		WorkLog workLog = new WorkLog(
				worker, field, job, workDate, payType, quantity, ratePerUnit,
				overtimeHours, overtimeRate, allowance, deduction, breakdown, notes);
		return workLogRepository.save(workLog);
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

	private void requireWorkerId(Long workerId) {
		if (workerId == null || workerId <= 0) {
			throw new IllegalArgumentException("workerId must be greater than zero");
		}
	}
}
