package com.kisankhata.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "work_logs")
public class WorkLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "worker_id", nullable = false)
	private Worker worker;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinTable(
			name = "work_log_fields",
			joinColumns = @JoinColumn(name = "work_log_id"),
			inverseJoinColumns = @JoinColumn(name = "field_id"))
	private Field field;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinTable(
			name = "work_log_jobs",
			joinColumns = @JoinColumn(name = "work_log_id"),
			inverseJoinColumns = @JoinColumn(name = "job_id"))
	private Job job;

	@Column(name = "work_date", nullable = false)
	private LocalDate workDate;

	@Enumerated(EnumType.STRING)
	@Column(name = "pay_type", nullable = false, length = 20)
	private PayType payType;

	@Column(nullable = false, precision = 12, scale = 3)
	private BigDecimal quantity;

	@Column(name = "rate_per_unit", nullable = false, precision = 12, scale = 2)
	private BigDecimal ratePerUnit;

	@Column(name = "overtime_hours", nullable = false, precision = 8, scale = 2)
	private BigDecimal overtimeHours;

	@Column(name = "overtime_rate", nullable = false, precision = 12, scale = 2)
	private BigDecimal overtimeRate;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal allowance;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal deduction;

	@Column(name = "gross_pay", nullable = false, precision = 12, scale = 2)
	private BigDecimal grossPay;

	@Column(name = "overtime_pay", nullable = false, precision = 12, scale = 2)
	private BigDecimal overtimePay;

	@Column(name = "net_pay", nullable = false, precision = 12, scale = 2)
	private BigDecimal netPay;

	@Column(length = 500)
	private String notes;

	@Column(name = "deduction_reason", length = 200)
	private String deductionReason;

	@Column(name = "contract_group_id", length = 36)
	private String contractGroupId;

	protected WorkLog() {
	}

	public WorkLog(
			Worker worker,
			LocalDate workDate,
			PayType payType,
			BigDecimal quantity,
			BigDecimal ratePerUnit,
			BigDecimal overtimeHours,
			BigDecimal overtimeRate,
			BigDecimal allowance,
			BigDecimal deduction,
			WageBreakdown wageBreakdown,
			String notes) {
		this(worker, null, null, workDate, payType, quantity, ratePerUnit,
				overtimeHours, overtimeRate, allowance, deduction, wageBreakdown, notes, null);
	}

	public WorkLog(
			Worker worker,
			Field field,
			Job job,
			LocalDate workDate,
			PayType payType,
			BigDecimal quantity,
			BigDecimal ratePerUnit,
			BigDecimal overtimeHours,
			BigDecimal overtimeRate,
			BigDecimal allowance,
			BigDecimal deduction,
			WageBreakdown wageBreakdown,
			String notes) {
		this(worker, field, job, workDate, payType, quantity, ratePerUnit, overtimeHours,
				overtimeRate, allowance, deduction, wageBreakdown, notes, null);
	}

	public WorkLog(
			Worker worker,
			Field field,
			Job job,
			LocalDate workDate,
			PayType payType,
			BigDecimal quantity,
			BigDecimal ratePerUnit,
			BigDecimal overtimeHours,
			BigDecimal overtimeRate,
			BigDecimal allowance,
			BigDecimal deduction,
			WageBreakdown wageBreakdown,
			String notes,
			String deductionReason) {
		this(worker, field, job, workDate, payType, quantity, ratePerUnit, overtimeHours,
				overtimeRate, allowance, deduction, wageBreakdown, notes, deductionReason, null);
	}

	public WorkLog(
			Worker worker,
			Field field,
			Job job,
			LocalDate workDate,
			PayType payType,
			BigDecimal quantity,
			BigDecimal ratePerUnit,
			BigDecimal overtimeHours,
			BigDecimal overtimeRate,
			BigDecimal allowance,
			BigDecimal deduction,
			WageBreakdown wageBreakdown,
			String notes,
			String deductionReason,
			String contractGroupId) {
		this.worker = worker;
		this.field = field;
		this.job = job;
		this.workDate = workDate;
		this.payType = payType;
		this.quantity = quantity;
		this.ratePerUnit = ratePerUnit;
		this.overtimeHours = overtimeHours;
		this.overtimeRate = overtimeRate;
		this.allowance = allowance;
		this.deduction = deduction;
		this.grossPay = wageBreakdown.grossPay();
		this.overtimePay = wageBreakdown.overtimePay();
		this.netPay = wageBreakdown.netPay();
		this.notes = notes;
		this.deductionReason = deductionReason;
		this.contractGroupId = contractGroupId;
	}

	public void update(
			Worker worker,
			Field field,
			Job job,
			LocalDate workDate,
			PayType payType,
			BigDecimal quantity,
			BigDecimal ratePerUnit,
			BigDecimal overtimeHours,
			BigDecimal overtimeRate,
			BigDecimal allowance,
			BigDecimal deduction,
			WageBreakdown wageBreakdown,
			String notes,
			String deductionReason) {
		this.worker = worker;
		this.field = field;
		this.job = job;
		this.workDate = workDate;
		this.payType = payType;
		this.quantity = quantity;
		this.ratePerUnit = ratePerUnit;
		this.overtimeHours = overtimeHours;
		this.overtimeRate = overtimeRate;
		this.allowance = allowance;
		this.deduction = deduction;
		this.grossPay = wageBreakdown.grossPay();
		this.overtimePay = wageBreakdown.overtimePay();
		this.netPay = wageBreakdown.netPay();
		this.notes = notes;
		this.deductionReason = deductionReason;
	}

	public Long getId() {
		return id;
	}

	public Worker getWorker() {
		return worker;
	}

	public Field getField() {
		return field;
	}

	public Job getJob() {
		return job;
	}

	public LocalDate getWorkDate() {
		return workDate;
	}

	public PayType getPayType() {
		return payType;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public BigDecimal getRatePerUnit() {
		return ratePerUnit;
	}

	public BigDecimal getOvertimeHours() {
		return overtimeHours;
	}

	public BigDecimal getOvertimeRate() {
		return overtimeRate;
	}

	public BigDecimal getAllowance() {
		return allowance;
	}

	public BigDecimal getDeduction() {
		return deduction;
	}

	public BigDecimal getGrossPay() {
		return grossPay;
	}

	public BigDecimal getOvertimePay() {
		return overtimePay;
	}

	public BigDecimal getNetPay() {
		return netPay;
	}

	public String getNotes() {
		return notes;
	}

	public String getDeductionReason() {
		return deductionReason;
	}

	public String getContractGroupId() {
		return contractGroupId;
	}
}
