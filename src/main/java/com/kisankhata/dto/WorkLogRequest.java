package com.kisankhata.dto;
import com.kisankhata.entity.PayType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WorkLogRequest(
		Long workerId,
		Long fieldId,
		Long jobId,
		LocalDate workDate,
		PayType payType,
		BigDecimal quantity,
		BigDecimal ratePerUnit,
		BigDecimal overtimeHours,
		BigDecimal overtimeRate,
		BigDecimal allowance,
		BigDecimal deduction,
		String notes) {
}
