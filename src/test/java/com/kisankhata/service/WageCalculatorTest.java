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
	void calculatesHourlyOvertimeAfterEightHoursAtOneAndAHalfRate() {
		var calculation = wageCalculator.calculateHourly(
				new BigDecimal("10"),
				new BigDecimal("60"),
				BigDecimal.ZERO,
				BigDecimal.ZERO);

		assertEquals(new BigDecimal("2"), calculation.overtimeHours());
		assertEquals(new BigDecimal("90.00"), calculation.overtimeRate());
		assertEquals(new BigDecimal("480.00"), calculation.breakdown().basePay());
		assertEquals(new BigDecimal("180.00"), calculation.breakdown().overtimePay());
		assertEquals(new BigDecimal("660.00"), calculation.breakdown().grossPay());
	}

	@Test
	void doesNotApplyHourlyOvertimeAtTheEightHourThreshold() {
		var calculation = wageCalculator.calculateHourly(
				new BigDecimal("8"),
				new BigDecimal("60"),
				BigDecimal.ZERO,
				BigDecimal.ZERO);

		assertEquals(BigDecimal.ZERO, calculation.overtimeHours());
		assertEquals(new BigDecimal("480.00"), calculation.breakdown().grossPay());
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
