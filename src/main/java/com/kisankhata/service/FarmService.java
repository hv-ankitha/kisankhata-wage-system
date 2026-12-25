package com.kisankhata.service;
import com.kisankhata.entity.Farm;
import com.kisankhata.repository.FarmRepository;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FarmService {

	private final FarmRepository farmRepository;

	public FarmService(FarmRepository farmRepository) {
		this.farmRepository = farmRepository;
	}

	@Transactional
	public Farm create(String name, String location) {
		return farmRepository.save(new Farm(normalizeName(name), normalizeLocation(location)));
	}

	@Transactional
	public Farm update(Long farmId, String name, String location) {
		if (farmId == null || farmId <= 0) {
			throw new IllegalArgumentException("farmId must be greater than zero");
		}
		Farm farm = farmRepository.findById(farmId)
				.orElseThrow(() -> new EntityNotFoundException("Farm not found: " + farmId));
		farm.update(normalizeName(name), normalizeLocation(location));
		return farm;
	}

	@Transactional(readOnly = true)
	public List<Farm> list() {
		return farmRepository.findAll();
	}

	private String normalizeName(String value) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("name is required");
		}
		String name = value.trim();
		if (name.length() > 120) {
			throw new IllegalArgumentException("name cannot exceed 120 characters");
		}
		return name;
	}

	private String normalizeLocation(String value) {
		String location = value == null || value.isBlank() ? null : value.trim();
		if (location != null && location.length() > 200) {
			throw new IllegalArgumentException("location cannot exceed 200 characters");
		}
		return location;
	}
}
