package com.kisankhata.service;

import com.kisankhata.entity.PayType;
import com.kisankhata.entity.WageRateFloor;
import com.kisankhata.repository.WageRateFloorRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WageRuleService {

	private final WageRateFloorRepository repository;

	public WageRuleService(WageRateFloorRepository repository) {
		this.repository = repository;
	}

	@Transactional(readOnly = true)
	public List<WageRateFloor> list() {
		return Arrays.stream(PayType.values())
				.map(type -> repository.findById(type)
						.orElseThrow(() -> new EntityNotFoundException("Missing wage floor for " + type)))
				.toList();
	}

	@Transactional
	public WageRateFloor update(PayType payType, BigDecimal minimumRate) {
		if (payType == null || minimumRate == null || minimumRate.signum() < 0) {
			throw new IllegalArgumentException("payType and a non-negative minimumRate are required");
		}
		BigDecimal normalized = minimumRate.setScale(2, RoundingMode.HALF_UP);
		WageRateFloor floor = repository.findById(payType)
				.orElseThrow(() -> new EntityNotFoundException("Wage floor not found for " + payType));
		floor.updateMinimumRate(normalized);
		return floor;
	}
}
