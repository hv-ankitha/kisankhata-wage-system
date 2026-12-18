package com.kisankhata.service;
import com.kisankhata.entity.Farm;
import com.kisankhata.entity.Job;
import com.kisankhata.repository.FarmRepository;
import com.kisankhata.repository.JobRepository;

import jakarta.persistence.EntityNotFoundException;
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
		requireFarmId(farmId);
		String normalizedName = requireText(name, "name");
		if (normalizedName.length() > 120) {
			throw new IllegalArgumentException("name cannot exceed 120 characters");
		}
		String normalizedDescription =
				description == null || description.isBlank() ? null : description.trim();
		if (normalizedDescription != null && normalizedDescription.length() > 500) {
			throw new IllegalArgumentException("description cannot exceed 500 characters");
		}

		Farm farm = farmRepository.findById(farmId)
				.orElseThrow(() -> new EntityNotFoundException("Farm not found: " + farmId));
		return jobRepository.save(new Job(farm, normalizedName, normalizedDescription));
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
}
