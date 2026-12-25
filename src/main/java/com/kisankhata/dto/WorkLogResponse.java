package com.kisankhata.dto;
import com.kisankhata.entity.Field;
import com.kisankhata.entity.Job;
import com.kisankhata.entity.PayType;
import com.kisankhata.entity.WorkLog;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WorkLogResponse(
		Long id,
		Long workerId,
		Long farmId,
		Long fieldId,
		String fieldName,
		String cropName,
		Long jobId,
		String jobName,
		LocalDate workDate,
		String payType,
		BigDecimal quantity,
		BigDecimal ratePerUnit,
		BigDecimal overtimeHours,
		BigDecimal overtimeRate,
		BigDecimal allowance,
		BigDecimal deduction,
		BigDecimal grossPay,
		BigDecimal overtimePay,
		BigDecimal netPay,
		String notes,
		String deductionReason,
		String contractGroupId) {

	public static WorkLogResponse from(WorkLog workLog) {
		var field = workLog.getField();
		var job = workLog.getJob();
		return new WorkLogResponse(
				workLog.getId(),
				workLog.getWorker().getId(),
				field == null ? null : field.getFarm().getId(),
				field == null ? null : field.getId(),
				field == null ? null : field.getName(),
				field == null ? null : field.getCropName(),
				job == null ? null : job.getId(),
				job == null ? null : job.getName(),
				workLog.getWorkDate(),
				workLog.getPayType().name(),
				workLog.getQuantity(),
				workLog.getRatePerUnit(),
				workLog.getOvertimeHours(),
				workLog.getOvertimeRate(),
				workLog.getAllowance(),
				workLog.getDeduction(),
				workLog.getGrossPay(),
				workLog.getOvertimePay(),
				workLog.getNetPay(),
				workLog.getNotes(),
				workLog.getDeductionReason(),
				workLog.getContractGroupId());
	}
}
