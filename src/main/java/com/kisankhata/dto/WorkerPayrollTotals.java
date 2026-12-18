package com.kisankhata.dto;

import java.math.BigDecimal;

public interface WorkerPayrollTotals {

	Long getWorkerId();

	String getWorkerName();

	Long getWorkLogCount();

	BigDecimal getGrossPay();

	BigDecimal getDeductions();

	BigDecimal getNetPay();
}
