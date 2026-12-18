package com.kisankhata.entity;

import java.math.BigDecimal;

public record WageBreakdown(
		BigDecimal basePay,
		BigDecimal overtimePay,
		BigDecimal grossPay,
		BigDecimal netPay) {
}
