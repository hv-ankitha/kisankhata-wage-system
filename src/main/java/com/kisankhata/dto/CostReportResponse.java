package com.kisankhata.dto;

import java.time.LocalDate;
import java.util.List;

public record CostReportResponse(
		String dimension,
		LocalDate periodStart,
		LocalDate periodEnd,
		List<CostReportRow> rows) {
}
