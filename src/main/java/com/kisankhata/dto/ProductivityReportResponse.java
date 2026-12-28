package com.kisankhata.dto;

import java.time.LocalDate;
import java.util.List;

public record ProductivityReportResponse(
		String dimension,
		LocalDate periodStart,
		LocalDate periodEnd,
		List<ProductivityReportRow> rows) {
}
