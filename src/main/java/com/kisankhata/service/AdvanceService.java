package com.kisankhata.service;
import com.kisankhata.entity.Advance;
import com.kisankhata.entity.AdvanceStatus;
import com.kisankhata.entity.UserAccount;
import com.kisankhata.entity.Worker;
import com.kisankhata.repository.AdvanceRepository;
import com.kisankhata.repository.UserAccountRepository;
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
	private final UserAccountRepository userAccountRepository;

	public AdvanceService(
			WorkerRepository workerRepository,
			AdvanceRepository advanceRepository,
			NotificationService notificationService,
			UserAccountRepository userAccountRepository) {
		this.workerRepository = workerRepository;
		this.advanceRepository = advanceRepository;
		this.notificationService = notificationService;
		this.userAccountRepository = userAccountRepository;
	}

	@Transactional
	public Advance request(
			Long workerId,
			LocalDate requestedDate,
			BigDecimal amount,
			String notes,
			Long requestedByUserId) {
		requireWorkerId(workerId);
		validateAdvance(requestedDate, amount, notes);
		Worker worker = workerRepository.findByIdForUpdate(workerId)
				.orElseThrow(() -> new EntityNotFoundException("Worker not found: " + workerId));
		if (!worker.isActive()) {
			throw new IllegalArgumentException("Cannot request an advance for an inactive worker");
		}
		UserAccount requester = userAccountRepository.findById(requestedByUserId)
				.orElseThrow(() -> new EntityNotFoundException("Requesting user not found"));
		BigDecimal roundedAmount = amount.setScale(2, RoundingMode.HALF_UP);
		if (roundedAmount.signum() <= 0) {
			throw new IllegalArgumentException("amount must be at least 0.01");
		}
		if (worker.getAdvanceLimit() == null) {
			throw new IllegalArgumentException("The owner must set an advance limit for this worker first");
		}
		BigDecimal committedAdvances = advanceRepository
				.findAllByWorker_IdOrderByGrantedDateDesc(workerId).stream()
				.map(advance -> advance.getStatus() == AdvanceStatus.PENDING
						? advance.getAmount() : advance.getOutstandingBalance())
				.filter(balance -> balance != null && balance.signum() > 0)
				.reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
		if (committedAdvances.add(roundedAmount).compareTo(worker.getAdvanceLimit()) > 0) {
			throw new IllegalArgumentException("Requested advance exceeds the worker's remaining advance limit");
		}
		Advance advance = advanceRepository.save(new Advance(
				worker, requestedDate, roundedAmount, notes, requester));
		notificationService.notifyWorker(workerId, "Advance request submitted",
				"Your advance request for " + roundedAmount.toPlainString() + " is awaiting owner approval.");
		return advance;
	}

	@Transactional
	public Advance decide(Long advanceId, boolean approved, String note, Long actorUserId) {
		if (advanceId == null || advanceId <= 0) {
			throw new IllegalArgumentException("advanceId must be greater than zero");
		}
		if (note != null && note.length() > 500) {
			throw new IllegalArgumentException("decision note cannot exceed 500 characters");
		}
		Advance advance = advanceRepository.findByIdForUpdate(advanceId)
				.orElseThrow(() -> new EntityNotFoundException("Advance not found: " + advanceId));
		UserAccount actor = userAccountRepository.findById(actorUserId)
				.orElseThrow(() -> new EntityNotFoundException("Approving user not found"));
		if (approved) {
			advance.approve(actor, note);
			notificationService.notifyWorker(advance.getWorker().getId(), "Advance approved",
					"Your advance request for " + advance.getAmount().toPlainString() + " was approved.");
		} else {
			advance.reject(actor, note);
			notificationService.notifyWorker(advance.getWorker().getId(), "Advance rejected",
					note == null || note.isBlank() ? "Your advance request was rejected." : note);
		}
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

	private void validateAdvance(LocalDate grantedDate, BigDecimal amount, String notes) {
		if (grantedDate == null || grantedDate.isAfter(LocalDate.now())) {
			throw new IllegalArgumentException("grantedDate must be today or earlier");
		}
		if (amount == null || amount.signum() <= 0) {
			throw new IllegalArgumentException("amount must be greater than zero");
		}
		if (notes != null && notes.length() > 500) {
			throw new IllegalArgumentException("notes cannot exceed 500 characters");
		}
	}
}
