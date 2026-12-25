package com.kisankhata.dto;

import java.time.LocalDate;
import com.kisankhata.entity.PaymentMode;

public record PayoutRequest(
		Long workerId,
		LocalDate periodStart,
		LocalDate periodEnd,
		LocalDate paidDate,
		PaymentMode paymentMode) {

	public PayoutRequest(Long workerId, LocalDate periodStart, LocalDate periodEnd, LocalDate paidDate) {
		this(workerId, periodStart, periodEnd, paidDate, PaymentMode.CASH);
	}
}
