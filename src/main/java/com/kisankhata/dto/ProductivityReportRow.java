package com.kisankhata.dto;

import java.math.BigDecimal;

public record ProductivityReportRow(
		String name,
		long workLogCount,
		long workerCount,
		BigDecimal dailyWorkDays,
		BigDecimal hourlyHours,
		BigDecimal pieceRateUnits,
		long contractTasks) {
}
