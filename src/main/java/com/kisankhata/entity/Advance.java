package com.kisankhata.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "worker_advances")
public class Advance {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "worker_id", nullable = false)
	private Worker worker;

	@Column(name = "granted_date", nullable = false)
	private LocalDate grantedDate;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;

	@Column(name = "outstanding_balance", nullable = false, precision = 12, scale = 2)
	private BigDecimal outstandingBalance;

	@Column(length = 500)
	private String notes;

	protected Advance() {
	}

	public Advance(Worker worker, LocalDate grantedDate, BigDecimal amount, String notes) {
		this.worker = worker;
		this.grantedDate = grantedDate;
		this.amount = amount;
		this.outstandingBalance = amount;
		this.notes = notes;
	}

	public void repay(BigDecimal repayment) {
		if (repayment == null || repayment.signum() <= 0 || repayment.compareTo(outstandingBalance) > 0) {
			throw new IllegalArgumentException("Repayment must be positive and no greater than the outstanding balance");
		}
		outstandingBalance = outstandingBalance.subtract(repayment);
	}

	public Long getId() {
		return id;
	}

	public Worker getWorker() {
		return worker;
	}

	public LocalDate getGrantedDate() {
		return grantedDate;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public BigDecimal getOutstandingBalance() {
		return outstandingBalance;
	}

	public String getNotes() {
		return notes;
	}
}
