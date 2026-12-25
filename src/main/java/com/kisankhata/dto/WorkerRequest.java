package com.kisankhata.dto;

import com.kisankhata.entity.PayType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record WorkerRequest(
		String fullName,
		String phone,
		String village,
		LocalDate joiningDate,
		PayType defaultPayType,
		BigDecimal defaultRate,
		BigDecimal advanceLimit) {

	public WorkerRequest(String fullName, String phone) {
		this(fullName, phone, null, null, PayType.DAILY, BigDecimal.ZERO, null);
	}
}
