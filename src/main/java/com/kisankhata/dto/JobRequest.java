package com.kisankhata.dto;

import com.kisankhata.entity.PayType;
import java.math.BigDecimal;

public record JobRequest(
		Long farmId,
		String name,
		String description,
		PayType payType,
		BigDecimal ratePerUnit,
		boolean hazardous,
		BigDecimal hazardAllowance) {

	public JobRequest(Long farmId, String name, String description) {
		this(farmId, name, description, PayType.DAILY, BigDecimal.ZERO, false, BigDecimal.ZERO);
	}
}
