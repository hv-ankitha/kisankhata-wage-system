package com.kisankhata.dto;

import com.kisankhata.entity.PayCycleType;
import java.time.LocalDate;

public record PayCycleRequest(
		String name,
		PayCycleType type,
		LocalDate periodStart,
		LocalDate periodEnd) {
}
