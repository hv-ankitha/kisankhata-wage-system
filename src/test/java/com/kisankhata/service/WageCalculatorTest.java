package com.kisankhata.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class WageCalculatorTest {

	private final WageCalculator wageCalculator = new WageCalculator();

	@Test
	void calculatesBaseOvertimeAllowanceAndDeduction() {
		var breakdown = wageCalculator.calculate(
				new BigDecimal("2"),
				new BigDecimal("500"),
				new BigDecimal("3"),
				new BigDecimal("100"),
				new BigDecimal("50"),
				new BigDecimal("75"));

		assertEquals(new BigDecimal("1000.00"), breakdown.basePay());
		assertEquals(new BigDecimal("300.00"), breakdown.overtimePay());
		assertEquals(new BigDecimal("1350.00"), breakdown.grossPay());
		assertEquals(new BigDecimal("1275.00"), breakdown.netPay());
	}

	@Test
	void roundsCurrencyToTwoDecimalPlaces() {
		var breakdown = wageCalculator.calculate(
				new BigDecimal("1"),
				new BigDecimal("10.555"),
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				BigDecimal.ZERO);

		assertEquals(new BigDecimal("10.56"), breakdown.basePay());
	}

	@Test
	void rejectsDeductionGreaterThanGrossPay() {
		assertThrows(IllegalArgumentException.class, () -> wageCalculator.calculate(
				BigDecimal.ONE,
				new BigDecimal("100"),
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				new BigDecimal("101")));
	}

	@Test
	void rejectsMissingOrNonPositiveQuantity() {
		assertThrows(IllegalArgumentException.class, () -> wageCalculator.calculate(
				BigDecimal.ZERO,
				BigDecimal.ONE,
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				BigDecimal.ZERO));
	}
}
