package com.kisankhata.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetRequest(
		Long farmId,
		LocalDate periodStart,
		LocalDate periodEnd,
		BigDecimal allocatedAmount) {
}
