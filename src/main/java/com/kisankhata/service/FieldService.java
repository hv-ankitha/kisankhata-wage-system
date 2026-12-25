package com.kisankhata.service;
import com.kisankhata.entity.Farm;
import com.kisankhata.entity.Field;
import com.kisankhata.repository.FarmRepository;
import com.kisankhata.repository.FieldRepository;

import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FieldService {

	private final FarmRepository farmRepository;
	private final FieldRepository fieldRepository;

	public FieldService(FarmRepository farmRepository, FieldRepository fieldRepository) {
		this.farmRepository = farmRepository;
		this.fieldRepository = fieldRepository;
	}

	@Transactional
	public Field create(Long farmId, String name, BigDecimal areaAcres, String cropName) {
		requireFarmId(farmId);
		String normalizedName = requireText(name, "name");
		if (normalizedName.length() > 120) {
			throw new IllegalArgumentException("name cannot exceed 120 characters");
		}
		if (areaAcres == null || areaAcres.signum() <= 0) {
			throw new IllegalArgumentException("areaAcres must be greater than zero");
		}
		BigDecimal roundedArea = areaAcres.setScale(3, RoundingMode.HALF_UP);
		if (roundedArea.signum() <= 0) {
			throw new IllegalArgumentException("areaAcres must be at least 0.001");
		}
		String normalizedCrop = cropName == null || cropName.isBlank() ? null : cropName.trim();
		if (normalizedCrop != null && normalizedCrop.length() > 120) {
			throw new IllegalArgumentException("cropName cannot exceed 120 characters");
		}

		Farm farm = farmRepository.findById(farmId)
				.orElseThrow(() -> new EntityNotFoundException("Farm not found: " + farmId));
		return fieldRepository.save(new Field(farm, normalizedName, roundedArea, normalizedCrop));
	}

	@Transactional
	public Field update(Long fieldId, Long farmId, String name, BigDecimal areaAcres, String cropName) {
		if (fieldId == null || fieldId <= 0) {
			throw new IllegalArgumentException("fieldId must be greater than zero");
		}
		requireFarmId(farmId);
		Field field = fieldRepository.findById(fieldId)
				.orElseThrow(() -> new EntityNotFoundException("Field not found: " + fieldId));
		Farm farm = farmRepository.findById(farmId)
				.orElseThrow(() -> new EntityNotFoundException("Farm not found: " + farmId));
		String normalizedName = requireText(name, "name");
		if (normalizedName.length() > 120) {
			throw new IllegalArgumentException("name cannot exceed 120 characters");
		}
		if (areaAcres == null || areaAcres.signum() <= 0) {
			throw new IllegalArgumentException("areaAcres must be greater than zero");
		}
		BigDecimal roundedArea = areaAcres.setScale(3, RoundingMode.HALF_UP);
		if (roundedArea.signum() <= 0) {
			throw new IllegalArgumentException("areaAcres must be at least 0.001");
		}
		String normalizedCrop = cropName == null || cropName.isBlank() ? null : cropName.trim();
		if (normalizedCrop != null && normalizedCrop.length() > 120) {
			throw new IllegalArgumentException("cropName cannot exceed 120 characters");
		}
		field.update(farm, normalizedName, roundedArea, normalizedCrop);
		return field;
	}

	@Transactional(readOnly = true)
	public List<Field> list(Long farmId) {
		if (farmId == null) {
			return fieldRepository.findAll();
		}
		requireFarmId(farmId);
		if (!farmRepository.existsById(farmId)) {
			throw new EntityNotFoundException("Farm not found: " + farmId);
		}
		return fieldRepository.findAllByFarm_IdOrderByName(farmId);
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
