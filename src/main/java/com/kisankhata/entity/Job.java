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
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;

@Entity
@Table(
		name = "farm_jobs",
		uniqueConstraints = @UniqueConstraint(
				name = "uk_farm_jobs_farm_name",
				columnNames = {"farm_id", "name"}))
public class Job {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "farm_id", nullable = false)
	private Farm farm;

	@Column(nullable = false, length = 120)
	private String name;

	@Column(length = 500)
	private String description;

	@Column(nullable = false)
	private boolean active;

	@Column(name = "pay_type", nullable = false, length = 20)
	@Enumerated(EnumType.STRING)
	private PayType payType;

	@Column(name = "rate_per_unit", nullable = false, precision = 12, scale = 2)
	private BigDecimal ratePerUnit;

	@Column(nullable = false)
	private boolean hazardous;

	@Column(name = "hazard_allowance", nullable = false, precision = 12, scale = 2)
	private BigDecimal hazardAllowance;

	protected Job() {
	}

	public Job(Farm farm, String name, String description) {
		this(farm, name, description, PayType.DAILY, BigDecimal.ZERO, false, BigDecimal.ZERO);
	}

	public Job(
			Farm farm,
			String name,
			String description,
			PayType payType,
			BigDecimal ratePerUnit,
			boolean hazardous,
			BigDecimal hazardAllowance) {
		this.farm = farm;
		this.name = name;
		this.description = description;
		this.payType = payType;
		this.ratePerUnit = ratePerUnit;
		this.hazardous = hazardous;
		this.hazardAllowance = hazardAllowance;
		this.active = true;
	}

	public void update(String name, String description, PayType payType, BigDecimal ratePerUnit,
			boolean hazardous, BigDecimal hazardAllowance) {
		this.name = name;
		this.description = description;
		this.payType = payType;
		this.ratePerUnit = ratePerUnit;
		this.hazardous = hazardous;
		this.hazardAllowance = hazardAllowance;
	}

	public void deactivate() {
		this.active = false;
	}

	public Long getId() {
		return id;
	}

	public Farm getFarm() {
		return farm;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public boolean isActive() {
		return active;
	}

	public PayType getPayType() {
		return payType;
	}

	public BigDecimal getRatePerUnit() {
		return ratePerUnit;
	}

	public boolean isHazardous() {
		return hazardous;
	}

	public BigDecimal getHazardAllowance() {
		return hazardAllowance;
	}
}
