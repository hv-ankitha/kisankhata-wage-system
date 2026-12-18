package com.kisankhata.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "payouts")
public class Payout {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "worker_id", nullable = false)
	private Worker worker;

	@Column(name = "period_start", nullable = false)
	private LocalDate periodStart;

	@Column(name = "period_end", nullable = false)
	private LocalDate periodEnd;

	@Column(name = "paid_date", nullable = false)
	private LocalDate paidDate;

	@Column(name = "gross_pay", nullable = false, precision = 12, scale = 2)
	private BigDecimal grossPay;

	@Column(name = "work_log_deductions", nullable = false, precision = 12, scale = 2)
	private BigDecimal workLogDeductions;

	@Column(name = "net_wages", nullable = false, precision = 12, scale = 2)
	private BigDecimal netWages;

	@Column(name = "advance_recovery", nullable = false, precision = 12, scale = 2)
	private BigDecimal advanceRecovery;

	@Column(name = "net_paid", nullable = false, precision = 12, scale = 2)
	private BigDecimal netPaid;

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "payout_work_logs",
			joinColumns = @JoinColumn(name = "payout_id"),
			inverseJoinColumns = @JoinColumn(name = "work_log_id"))
	private List<WorkLog> workLogs;

	protected Payout() {
	}

	public Payout(
			Worker worker,
			LocalDate periodStart,
			LocalDate periodEnd,
			LocalDate paidDate,
			BigDecimal grossPay,
			BigDecimal workLogDeductions,
			BigDecimal netWages,
			BigDecimal advanceRecovery,
			List<WorkLog> workLogs) {
		this.worker = worker;
		this.periodStart = periodStart;
		this.periodEnd = periodEnd;
		this.paidDate = paidDate;
		this.grossPay = grossPay;
		this.workLogDeductions = workLogDeductions;
		this.netWages = netWages;
		this.advanceRecovery = advanceRecovery;
		this.netPaid = netWages.subtract(advanceRecovery);
		this.workLogs = new ArrayList<>(workLogs);
	}

	public Long getId() {
		return id;
	}

	public Worker getWorker() {
		return worker;
	}

	public LocalDate getPeriodStart() {
		return periodStart;
	}

	public LocalDate getPeriodEnd() {
		return periodEnd;
	}

	public LocalDate getPaidDate() {
		return paidDate;
	}

	public BigDecimal getGrossPay() {
		return grossPay;
	}

	public BigDecimal getWorkLogDeductions() {
		return workLogDeductions;
	}

	public BigDecimal getNetWages() {
		return netWages;
	}

	public BigDecimal getAdvanceRecovery() {
		return advanceRecovery;
	}

	public BigDecimal getNetPaid() {
		return netPaid;
	}

	public List<WorkLog> getWorkLogs() {
		return workLogs;
	}
}
