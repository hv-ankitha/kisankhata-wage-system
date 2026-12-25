package com.kisankhata.dto;

import java.util.List;

public record PayCycleSummaryResponse(
		PayCycleResponse cycle,
		List<PayCycleWorkerSummary> workers,
		long unpaidWorkLogCount) {
}
