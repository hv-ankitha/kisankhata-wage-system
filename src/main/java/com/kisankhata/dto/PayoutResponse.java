package com.kisankhata.dto;
import com.kisankhata.entity.Payout;
import com.kisankhata.entity.WorkLog;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PayoutResponse(
		Long id,
		Long workerId,
		LocalDate periodStart,
		LocalDate periodEnd,
		LocalDate paidDate,
		BigDecimal grossPay,
		BigDecimal workLogDeductions,
		BigDecimal netWages,
		BigDecimal advanceRecovery,
		BigDecimal netPaid,
		List<Long> workLogIds,
		Long cycleId,
		String paymentMode,
		String receiptCode) {

	public static PayoutResponse from(Payout payout) {
		return new PayoutResponse(
				payout.getId(),
				payout.getWorker().getId(),
				payout.getPeriodStart(),
				payout.getPeriodEnd(),
				payout.getPaidDate(),
				payout.getGrossPay(),
				payout.getWorkLogDeductions(),
				payout.getNetWages(),
				payout.getAdvanceRecovery(),
				payout.getNetPaid(),
				payout.getWorkLogs().stream().map(workLog -> workLog.getId()).toList(),
				payout.getCycle() == null ? null : payout.getCycle().getId(),
				payout.getPaymentMode().name(),
				payout.getReceiptCode());
	}
}
