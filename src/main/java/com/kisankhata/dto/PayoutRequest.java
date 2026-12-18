package com.kisankhata.dto;

import java.time.LocalDate;

public record PayoutRequest(
		Long workerId,
		LocalDate periodStart,
		LocalDate periodEnd,
		LocalDate paidDate) {
}
