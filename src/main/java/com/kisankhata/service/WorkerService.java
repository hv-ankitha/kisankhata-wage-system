package com.kisankhata.service;
import com.kisankhata.entity.Worker;
import com.kisankhata.entity.PayType;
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
public class WorkerService {

	private final WorkerRepository workerRepository;
	private final UserAccountRepository userAccountRepository;

	public WorkerService(WorkerRepository workerRepository, UserAccountRepository userAccountRepository) {
		this.workerRepository = workerRepository;
		this.userAccountRepository = userAccountRepository;
	}

	@Transactional
	public Worker register(String fullName, String phone) {
		return register(fullName, phone, null, LocalDate.now(), PayType.DAILY, BigDecimal.ZERO, null);
	}

	@Transactional
	public Worker register(
			String fullName,
			String phone,
			String village,
			LocalDate joiningDate,
			PayType defaultPayType,
			BigDecimal defaultRate) {
		return register(fullName, phone, village, joiningDate, defaultPayType, defaultRate, null);
	}

	@Transactional
	public Worker register(
			String fullName,
			String phone,
			String village,
			LocalDate joiningDate,
			PayType defaultPayType,
			BigDecimal defaultRate,
			BigDecimal advanceLimit) {
		String normalizedName = requireText(fullName, "fullName");
		String normalizedPhone = requireText(phone, "phone");
		PayType normalizedPayType = defaultPayType == null ? PayType.DAILY : defaultPayType;
		BigDecimal normalizedRate = defaultRate == null ? BigDecimal.ZERO : defaultRate;
		BigDecimal normalizedAdvanceLimit = normalizeAdvanceLimit(advanceLimit);
		validateWorker(normalizedName, normalizedPhone, village, joiningDate,
				normalizedPayType, normalizedRate);
		return workerRepository.save(new Worker(normalizedName, normalizedPhone,
				normalizeOptional(village), joiningDate == null ? LocalDate.now() : joiningDate,
				normalizedPayType, normalizeRate(normalizedRate), normalizedAdvanceLimit));
	}

	@Transactional
	public Worker update(
			Long workerId,
			String fullName,
			String phone,
			String village,
			LocalDate joiningDate,
			PayType defaultPayType,
			BigDecimal defaultRate,
			BigDecimal advanceLimit) {
		if (workerId == null || workerId <= 0) {
			throw new IllegalArgumentException("workerId must be greater than zero");
		}
		Worker worker = workerRepository.findByIdForUpdate(workerId)
				.orElseThrow(() -> new EntityNotFoundException("Worker not found: " + workerId));
		String normalizedName = requireText(fullName, "fullName");
		String normalizedPhone = requireText(phone, "phone");
		PayType normalizedPayType = defaultPayType == null ? worker.getDefaultPayType() : defaultPayType;
		BigDecimal normalizedRate = defaultRate == null ? worker.getDefaultRate() : defaultRate;
		BigDecimal normalizedAdvanceLimit = advanceLimit == null ? worker.getAdvanceLimit()
				: normalizeAdvanceLimit(advanceLimit);
		LocalDate normalizedJoiningDate = joiningDate == null ? worker.getJoiningDate() : joiningDate;
		validateWorker(normalizedName, normalizedPhone, village, normalizedJoiningDate,
				normalizedPayType, normalizedRate);
		if (workerRepository.existsByPhoneAndIdNot(normalizedPhone, workerId)) {
			throw new IllegalArgumentException("phone is already in use");
		}
		worker.updateProfile(normalizedName, normalizedPhone, normalizeOptional(village),
				normalizedJoiningDate, normalizedPayType, normalizeRate(normalizedRate), normalizedAdvanceLimit);
		return worker;
	}

	@Transactional
	public Worker update(
			Long workerId,
			String fullName,
			String phone,
			String village,
			LocalDate joiningDate,
			PayType defaultPayType,
			BigDecimal defaultRate) {
		return update(workerId, fullName, phone, village, joiningDate, defaultPayType, defaultRate, null);
	}

	@Transactional
	public Worker deactivate(Long workerId) {
		if (workerId == null || workerId <= 0) {
			throw new IllegalArgumentException("workerId must be greater than zero");
		}
		Worker worker = workerRepository.findByIdForUpdate(workerId)
				.orElseThrow(() -> new EntityNotFoundException("Worker not found: " + workerId));
		worker.deactivate();
		userAccountRepository.findByWorker_Id(workerId).ifPresent(account -> account.deactivate());
		return worker;
	}

	@Transactional(readOnly = true)
	public List<Worker> list() {
		return workerRepository.findAll();
	}

	private String requireText(String value, String fieldName) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(fieldName + " is required");
		}
		return value.trim();
	}

	private void validateWorker(
			String fullName,
			String phone,
			String village,
			LocalDate joiningDate,
			PayType payType,
			BigDecimal rate) {
		if (fullName.length() > 120) {
			throw new IllegalArgumentException("fullName exceeds its maximum length");
		}
		if (!phone.matches("[0-9]{10}")) {
			throw new IllegalArgumentException("phone must contain exactly 10 digits");
		}
		if (village != null && village.trim().length() > 120) {
			throw new IllegalArgumentException("village cannot exceed 120 characters");
		}
		if (joiningDate != null && joiningDate.isAfter(LocalDate.now())) {
			throw new IllegalArgumentException("joiningDate cannot be in the future");
		}
		if (payType == null || rate == null || rate.signum() < 0) {
			throw new IllegalArgumentException("defaultPayType is required and defaultRate cannot be negative");
		}
	}

	private BigDecimal normalizeRate(BigDecimal rate) {
		if (rate == null || rate.signum() < 0) {
			throw new IllegalArgumentException("defaultRate cannot be negative");
		}
		return rate.setScale(2, RoundingMode.HALF_UP);
	}

	private BigDecimal normalizeAdvanceLimit(BigDecimal limit) {
		if (limit == null) {
			return null;
		}
		if (limit.signum() < 0) {
			throw new IllegalArgumentException("advanceLimit cannot be negative");
		}
		return limit.setScale(2, RoundingMode.HALF_UP);
	}

	private String normalizeOptional(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}
}
