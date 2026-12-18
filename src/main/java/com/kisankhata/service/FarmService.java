package com.kisankhata.service;
import com.kisankhata.entity.Farm;
import com.kisankhata.repository.FarmRepository;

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
		String normalizedName = requireText(name, "name");
		if (normalizedName.length() > 120) {
			throw new IllegalArgumentException("name cannot exceed 120 characters");
		}
		String normalizedLocation = location == null || location.isBlank() ? null : location.trim();
		if (normalizedLocation != null && normalizedLocation.length() > 200) {
			throw new IllegalArgumentException("location cannot exceed 200 characters");
		}
		return farmRepository.save(new Farm(normalizedName, normalizedLocation));
	}

	@Transactional(readOnly = true)
	public List<Farm> list() {
		return farmRepository.findAll();
	}

	private String requireText(String value, String fieldName) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(fieldName + " is required");
		}
		return value.trim();
	}
}
