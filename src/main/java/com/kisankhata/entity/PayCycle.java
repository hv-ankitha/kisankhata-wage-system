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
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pay_cycles")
public class PayCycle {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120, unique = true)
	private String name;

	@Enumerated(EnumType.STRING)
	@Column(name = "cycle_type", nullable = false, length = 20)
	private PayCycleType type;

	@Column(name = "period_start", nullable = false)
	private LocalDate periodStart;

	@Column(name = "period_end", nullable = false)
	private LocalDate periodEnd;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private PayCycleStatus status;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "created_by", nullable = false)
	private UserAccount createdBy;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "closed_by")
	private UserAccount closedBy;

	@Column(name = "closed_at")
	private LocalDateTime closedAt;

	protected PayCycle() {
	}

	public PayCycle(
			String name,
			PayCycleType type,
			LocalDate periodStart,
			LocalDate periodEnd,
			UserAccount createdBy) {
		this.name = name;
		this.type = type;
		this.periodStart = periodStart;
		this.periodEnd = periodEnd;
		this.createdBy = createdBy;
		this.status = PayCycleStatus.OPEN;
		this.createdAt = LocalDateTime.now();
	}

	public void close(UserAccount actor) {
		if (status != PayCycleStatus.OPEN) {
			throw new IllegalStateException("Pay cycle is already closed");
		}
		status = PayCycleStatus.CLOSED;
		closedBy = actor;
		closedAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public PayCycleType getType() {
		return type;
	}

	public LocalDate getPeriodStart() {
		return periodStart;
	}

	public LocalDate getPeriodEnd() {
		return periodEnd;
	}

	public PayCycleStatus getStatus() {
		return status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getClosedAt() {
		return closedAt;
	}
}
