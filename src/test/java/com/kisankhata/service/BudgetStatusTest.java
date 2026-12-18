package com.kisankhata.service;
import com.kisankhata.dto.BudgetStatus;
import com.kisankhata.entity.Farm;
import com.kisankhata.entity.FarmBudget;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class BudgetStatusTest {

	@Test
	void reportsRemainingBudgetWhenSpendingIsWithinAllocation() {
		FarmBudget budget = new FarmBudget(
				new Farm("North Farm", "Village"),
				LocalDate.now().minusDays(7),
				LocalDate.now(),
				new BigDecimal("1000.00"));

		BudgetStatus status = BudgetStatus.from(budget, new BigDecimal("750.00"));

		assertEquals(new BigDecimal("250.00"), status.remainingAmount());
		assertEquals("WITHIN_BUDGET", status.status());
	}

	@Test
	void marksBudgetOverrun() {
		FarmBudget budget = new FarmBudget(
				new Farm("North Farm", "Village"),
				LocalDate.now().minusDays(7),
				LocalDate.now(),
				new BigDecimal("1000.00"));

		BudgetStatus status = BudgetStatus.from(budget, new BigDecimal("1200.00"));

		assertEquals(new BigDecimal("-200.00"), status.remainingAmount());
		assertEquals("OVER_BUDGET", status.status());
	}
}
