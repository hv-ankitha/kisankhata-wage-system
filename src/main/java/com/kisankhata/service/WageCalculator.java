package com.kisankhata.service;
import com.kisankhata.entity.WageBreakdown;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class WageCalculator {

	private static final int CURRENCY_SCALE = 2;
	private static final BigDecimal ZERO = BigDecimal.ZERO;

	public WageBreakdown calculate(
			BigDecimal quantity,
			BigDecimal ratePerUnit,
			BigDecimal overtimeHours,
			BigDecimal overtimeRate,
			BigDecimal allowance,
			BigDecimal deduction) {
		requirePositive(quantity, "quantity");
		requireNonNegative(ratePerUnit, "ratePerUnit");
		requireNonNegative(overtimeHours, "overtimeHours");
		requireNonNegative(overtimeRate, "overtimeRate");
		requireNonNegative(allowance, "allowance");
		requireNonNegative(deduction, "deduction");

		BigDecimal basePay = currencyAmount(quantity.multiply(ratePerUnit));
		BigDecimal overtimePay = currencyAmount(overtimeHours.multiply(overtimeRate));
		BigDecimal grossPay = currencyAmount(basePay.add(overtimePay).add(allowance));
		if (deduction.compareTo(grossPay) > 0) {
			throw new IllegalArgumentException("deduction cannot exceed gross pay");
		}

		BigDecimal netPay = currencyAmount(grossPay.subtract(deduction));
		return new WageBreakdown(basePay, overtimePay, grossPay, netPay);
	}

	private void requirePositive(BigDecimal value, String fieldName) {
		if (value == null || value.compareTo(ZERO) <= 0) {
			throw new IllegalArgumentException(fieldName + " must be greater than zero");
		}
	}

	private void requireNonNegative(BigDecimal value, String fieldName) {
		if (value == null || value.compareTo(ZERO) < 0) {
			throw new IllegalArgumentException(fieldName + " cannot be negative");
		}
	}

	private BigDecimal currencyAmount(BigDecimal amount) {
		return amount.setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);
	}
}
