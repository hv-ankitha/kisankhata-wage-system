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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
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

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private AdvanceStatus status;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "requested_by")
	private UserAccount requestedBy;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "decided_by")
	private UserAccount decidedBy;

	@Column(name = "decision_note", length = 500)
	private String decisionNote;

	@Column(name = "decided_at")
	private LocalDateTime decidedAt;

	protected Advance() {
	}

	public Advance(Worker worker, LocalDate grantedDate, BigDecimal amount, String notes) {
		this(worker, grantedDate, amount, notes, null, AdvanceStatus.APPROVED);
	}

	public Advance(
			Worker worker,
			LocalDate grantedDate,
			BigDecimal amount,
			String notes,
			UserAccount requestedBy) {
		this(worker, grantedDate, amount, notes, requestedBy, AdvanceStatus.PENDING);
	}

	private Advance(
			Worker worker,
			LocalDate grantedDate,
			BigDecimal amount,
			String notes,
			UserAccount requestedBy,
			AdvanceStatus status) {
		this.worker = worker;
		this.grantedDate = grantedDate;
		this.amount = amount;
		this.outstandingBalance = status == AdvanceStatus.APPROVED ? amount : BigDecimal.ZERO.setScale(2);
		this.notes = notes;
		this.requestedBy = requestedBy;
		this.status = status;
		if (status == AdvanceStatus.APPROVED) {
			this.decidedAt = LocalDateTime.now();
		}
	}

	public void approve(UserAccount actor, String note) {
		decide(actor, note, AdvanceStatus.APPROVED);
		outstandingBalance = amount;
	}

	public void reject(UserAccount actor, String note) {
		decide(actor, note, AdvanceStatus.REJECTED);
		outstandingBalance = BigDecimal.ZERO.setScale(2);
	}

	private void decide(UserAccount actor, String note, AdvanceStatus newStatus) {
		if (status != AdvanceStatus.PENDING) {
			throw new IllegalStateException("Only a pending advance can be approved or rejected");
		}
		status = newStatus;
		decidedBy = actor;
		decisionNote = note;
		decidedAt = LocalDateTime.now();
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

	public AdvanceStatus getStatus() {
		return status;
	}

	public UserAccount getRequestedBy() {
		return requestedBy;
	}

	public UserAccount getDecidedBy() {
		return decidedBy;
	}

	public String getDecisionNote() {
		return decisionNote;
	}

	public LocalDateTime getDecidedAt() {
		return decidedAt;
	}
}
