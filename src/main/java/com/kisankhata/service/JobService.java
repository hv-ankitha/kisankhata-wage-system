package com.kisankhata.service;
import com.kisankhata.entity.Farm;
import com.kisankhata.entity.Job;
import com.kisankhata.entity.PayType;
import com.kisankhata.repository.FarmRepository;
import com.kisankhata.repository.JobRepository;

import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobService {

	private final FarmRepository farmRepository;
	private final JobRepository jobRepository;

	public JobService(FarmRepository farmRepository, JobRepository jobRepository) {
		this.farmRepository = farmRepository;
		this.jobRepository = jobRepository;
	}

	@Transactional
	public Job create(Long farmId, String name, String description) {
		return create(farmId, name, description, PayType.DAILY, BigDecimal.ZERO, false, BigDecimal.ZERO);
	}

	@Transactional
	public Job create(
			Long farmId,
			String name,
			String description,
			PayType payType,
			BigDecimal ratePerUnit,
			boolean hazardous,
			BigDecimal hazardAllowance) {
		requireFarmId(farmId);
		Farm farm = farmRepository.findById(farmId)
				.orElseThrow(() -> new EntityNotFoundException("Farm not found: " + farmId));
		Job job = new Job(farm, normalizeName(name), normalizeDescription(description),
				defaultPayType(payType), normalizeRate(ratePerUnit, "ratePerUnit"),
				hazardous, normalizeRate(hazardAllowance, "hazardAllowance"));
		if (!hazardous && job.getHazardAllowance().signum() > 0) {
			throw new IllegalArgumentException("hazardAllowance requires hazardous to be true");
		}
		return jobRepository.save(job);
	}

	@Transactional
	public Job update(
			Long jobId,
			String name,
			String description,
			PayType payType,
			BigDecimal ratePerUnit,
			boolean hazardous,
			BigDecimal hazardAllowance) {
		if (jobId == null || jobId <= 0) {
			throw new IllegalArgumentException("jobId must be greater than zero");
		}
		Job job = jobRepository.findById(jobId)
				.orElseThrow(() -> new EntityNotFoundException("Job not found: " + jobId));
		BigDecimal normalizedHazardAllowance = normalizeRate(hazardAllowance, "hazardAllowance");
		if (!hazardous && normalizedHazardAllowance.signum() > 0) {
			throw new IllegalArgumentException("hazardAllowance requires hazardous to be true");
		}
		job.update(normalizeName(name), normalizeDescription(description),
				defaultPayType(payType), normalizeRate(ratePerUnit, "ratePerUnit"),
				hazardous, normalizedHazardAllowance);
		return job;
	}

	@Transactional
	public Job deactivate(Long jobId) {
		if (jobId == null || jobId <= 0) {
			throw new IllegalArgumentException("jobId must be greater than zero");
		}
		Job job = jobRepository.findById(jobId)
				.orElseThrow(() -> new EntityNotFoundException("Job not found: " + jobId));
		job.deactivate();
		return job;
	}

	@Transactional(readOnly = true)
	public List<Job> list(Long farmId) {
		if (farmId == null) {
			return jobRepository.findAll();
		}
		requireFarmId(farmId);
		if (!farmRepository.existsById(farmId)) {
			throw new EntityNotFoundException("Farm not found: " + farmId);
		}
		return jobRepository.findAllByFarm_IdOrderByName(farmId);
	}

	private void requireFarmId(Long farmId) {
		if (farmId == null || farmId <= 0) {
			throw new IllegalArgumentException("farmId must be greater than zero");
		}
	}

	private String requireText(String value, String fieldName) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(fieldName + " is required");
		}
		return value.trim();
	}

	private String normalizeName(String name) {
		String normalized = requireText(name, "name");
		if (normalized.length() > 120) {
			throw new IllegalArgumentException("name cannot exceed 120 characters");
		}
		return normalized;
	}

	private String normalizeDescription(String description) {
		String normalized = description == null || description.isBlank() ? null : description.trim();
		if (normalized != null && normalized.length() > 500) {
			throw new IllegalArgumentException("description cannot exceed 500 characters");
		}
		return normalized;
	}

	private PayType defaultPayType(PayType payType) {
		return payType == null ? PayType.DAILY : payType;
	}

	private BigDecimal normalizeRate(BigDecimal value, String fieldName) {
		if (value == null) {
			return BigDecimal.ZERO.setScale(2);
		}
		if (value.signum() < 0) {
			throw new IllegalArgumentException(fieldName + " cannot be negative");
		}
		return value.setScale(2, java.math.RoundingMode.HALF_UP);
	}
}
