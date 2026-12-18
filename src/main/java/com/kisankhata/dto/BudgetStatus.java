package com.kisankhata.dto;
import com.kisankhata.entity.FarmBudget;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetStatus(
		Long id,
		Long farmId,
		LocalDate periodStart,
		LocalDate periodEnd,
		BigDecimal allocatedAmount,
		BigDecimal spentAmount,
		BigDecimal remainingAmount,
		String status) {

	public static BudgetStatus from(FarmBudget budget, BigDecimal spentAmount) {
		BigDecimal remainingAmount = budget.getAllocatedAmount().subtract(spentAmount);
		String status = remainingAmount.signum() < 0 ? "OVER_BUDGET" : "WITHIN_BUDGET";
		return new BudgetStatus(
				budget.getId(),
				budget.getFarm().getId(),
				budget.getPeriodStart(),
				budget.getPeriodEnd(),
				budget.getAllocatedAmount(),
				spentAmount,
				remainingAmount,
				status);
	}
}
