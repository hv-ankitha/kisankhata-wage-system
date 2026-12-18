package com.kisankhata.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetResponse(
		Long id,
		Long farmId,
		LocalDate periodStart,
		LocalDate periodEnd,
		BigDecimal allocatedAmount,
		BigDecimal spentAmount,
		BigDecimal remainingAmount,
		String status) {

	public static BudgetResponse from(BudgetStatus budgetStatus) {
		return new BudgetResponse(
				budgetStatus.id(),
				budgetStatus.farmId(),
				budgetStatus.periodStart(),
				budgetStatus.periodEnd(),
				budgetStatus.allocatedAmount(),
				budgetStatus.spentAmount(),
				budgetStatus.remainingAmount(),
				budgetStatus.status());
	}
}
