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
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
		name = "farm_budgets",
		uniqueConstraints = @UniqueConstraint(
				name = "uk_farm_budget_period",
				columnNames = {"farm_id", "period_start", "period_end"}))
public class FarmBudget {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "farm_id", nullable = false)
	private Farm farm;

	@Column(name = "period_start", nullable = false)
	private LocalDate periodStart;

	@Column(name = "period_end", nullable = false)
	private LocalDate periodEnd;

	@Column(name = "allocated_amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal allocatedAmount;

	protected FarmBudget() {
	}

	public FarmBudget(Farm farm, LocalDate periodStart, LocalDate periodEnd, BigDecimal allocatedAmount) {
		this.farm = farm;
		this.periodStart = periodStart;
		this.periodEnd = periodEnd;
		this.allocatedAmount = allocatedAmount;
	}

	public Long getId() {
		return id;
	}

	public Farm getFarm() {
		return farm;
	}

	public LocalDate getPeriodStart() {
		return periodStart;
	}

	public LocalDate getPeriodEnd() {
		return periodEnd;
	}

	public BigDecimal getAllocatedAmount() {
		return allocatedAmount;
	}

	public void updateAllocatedAmount(BigDecimal allocatedAmount) {
		this.allocatedAmount = allocatedAmount;
	}
}
