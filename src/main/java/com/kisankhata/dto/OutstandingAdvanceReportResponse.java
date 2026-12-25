package com.kisankhata.dto;

import java.math.BigDecimal;
import java.util.List;

public record OutstandingAdvanceReportResponse(
		BigDecimal totalOutstanding,
		List<AdvanceResponse> advances) {
}
