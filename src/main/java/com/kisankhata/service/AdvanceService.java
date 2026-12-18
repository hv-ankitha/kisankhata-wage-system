package com.kisankhata.service;
import com.kisankhata.entity.Advance;
import com.kisankhata.entity.Worker;
import com.kisankhata.repository.AdvanceRepository;
import com.kisankhata.repository.WorkerRepository;

import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdvanceService {

	private final WorkerRepository workerRepository;
	private final AdvanceRepository advanceRepository;
	private final NotificationService notificationService;

	public AdvanceService(
			WorkerRepository workerRepository,
			AdvanceRepository advanceRepository,
			NotificationService notificationService) {
		this.workerRepository = workerRepository;
		this.advanceRepository = advanceRepository;
		this.notificationService = notificationService;
	}

	@Transactional
	public Advance grant(Long workerId, LocalDate grantedDate, BigDecimal amount, String notes) {
		requireWorkerId(workerId);
		if (grantedDate == null || grantedDate.isAfter(LocalDate.now())) {
			throw new IllegalArgumentException("grantedDate must be today or earlier");
		}
		if (amount == null || amount.signum() <= 0) {
			throw new IllegalArgumentException("amount must be greater than zero");
		}
		if (notes != null && notes.length() > 500) {
			throw new IllegalArgumentException("notes cannot exceed 500 characters");
		}

		Worker worker = workerRepository.findByIdForUpdate(workerId)
				.orElseThrow(() -> new EntityNotFoundException("Worker not found: " + workerId));
		if (!worker.isActive()) {
			throw new IllegalArgumentException("Cannot grant an advance to an inactive worker");
		}

		BigDecimal roundedAmount = amount.setScale(2, RoundingMode.HALF_UP);
		if (roundedAmount.signum() <= 0) {
			throw new IllegalArgumentException("amount must be at least 0.01");
		}
		Advance advance = advanceRepository.save(new Advance(worker, grantedDate, roundedAmount, notes));
		notificationService.notifyWorker(
				workerId,
				"Advance recorded",
				"An advance of " + roundedAmount.toPlainString() + " has been recorded.");
		return advance;
	}

	@Transactional(readOnly = true)
	public List<Advance> list(Long workerId) {
		if (workerId == null) {
			return advanceRepository.findAll();
		}
		requireWorkerId(workerId);
		if (!workerRepository.existsById(workerId)) {
			throw new EntityNotFoundException("Worker not found: " + workerId);
		}
		return advanceRepository.findAllByWorker_IdOrderByGrantedDateDesc(workerId);
	}

	private void requireWorkerId(Long workerId) {
		if (workerId == null || workerId <= 0) {
			throw new IllegalArgumentException("workerId must be greater than zero");
		}
	}
}
