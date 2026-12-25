package com.kisankhata.dto;

import java.math.BigDecimal;

public record CostReportRow(
		String key,
		String name,
		long workLogCount,
		BigDecimal grossPay,
		BigDecimal deductions,
		BigDecimal netPay) {
}
