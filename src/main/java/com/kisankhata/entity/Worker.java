package com.kisankhata.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "workers")
public class Worker {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "full_name", nullable = false, length = 120)
	private String fullName;

	@Column(nullable = false, unique = true, length = 30)
	private String phone;

	@Column(nullable = false)
	private boolean active;

	@Column(length = 120)
	private String village;

	@Column(name = "joining_date")
	private LocalDate joiningDate;

	@Column(name = "default_pay_type", nullable = false, length = 20)
	@Enumerated(EnumType.STRING)
	private PayType defaultPayType;

	@Column(name = "default_rate", nullable = false, precision = 12, scale = 2)
	private BigDecimal defaultRate;

	@Column(name = "advance_limit", precision = 12, scale = 2)
	private BigDecimal advanceLimit;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	protected Worker() {
	}

	public Worker(String fullName, String phone) {
		this(fullName, phone, null, LocalDate.now(), PayType.DAILY, BigDecimal.ZERO);
	}

	public Worker(
			String fullName,
			String phone,
			String village,
			LocalDate joiningDate,
			PayType defaultPayType,
			BigDecimal defaultRate,
			BigDecimal advanceLimit) {
		this.fullName = fullName;
		this.phone = phone;
		this.village = village;
		this.joiningDate = joiningDate;
		this.defaultPayType = defaultPayType;
		this.defaultRate = defaultRate;
		this.advanceLimit = advanceLimit;
		this.active = true;
		this.createdAt = LocalDateTime.now();
	}

	public Worker(
			String fullName,
			String phone,
			String village,
			LocalDate joiningDate,
			PayType defaultPayType,
			BigDecimal defaultRate) {
		this(fullName, phone, village, joiningDate, defaultPayType, defaultRate, null);
	}

	public void updateProfile(
			String fullName,
			String phone,
			String village,
			LocalDate joiningDate,
			PayType defaultPayType,
			BigDecimal defaultRate,
			BigDecimal advanceLimit) {
		this.fullName = fullName;
		this.phone = phone;
		this.village = village;
		this.joiningDate = joiningDate;
		this.defaultPayType = defaultPayType;
		this.defaultRate = defaultRate;
		this.advanceLimit = advanceLimit;
	}

	public void updateProfile(
			String fullName,
			String phone,
			String village,
			LocalDate joiningDate,
			PayType defaultPayType,
			BigDecimal defaultRate) {
		updateProfile(fullName, phone, village, joiningDate, defaultPayType, defaultRate, advanceLimit);
	}

	public void deactivate() {
		this.active = false;
	}

	public Long getId() {
		return id;
	}

	public String getFullName() {
		return fullName;
	}

	public String getPhone() {
		return phone;
	}

	public boolean isActive() {
		return active;
	}

	public String getVillage() {
		return village;
	}

	public LocalDate getJoiningDate() {
		return joiningDate;
	}

	public PayType getDefaultPayType() {
		return defaultPayType;
	}

	public BigDecimal getDefaultRate() {
		return defaultRate;
	}

	public BigDecimal getAdvanceLimit() {
		return advanceLimit;
	}
}
