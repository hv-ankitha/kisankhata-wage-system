package com.kisankhata.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "wage_rate_floors")
public class WageRateFloor {

	@Id
	@Enumerated(EnumType.STRING)
	@Column(name = "pay_type", length = 20)
	private PayType payType;

	@Column(name = "minimum_rate", nullable = false, precision = 12, scale = 2)
	private BigDecimal minimumRate;

	protected WageRateFloor() {
	}

	public WageRateFloor(PayType payType, BigDecimal minimumRate) {
		this.payType = payType;
		this.minimumRate = minimumRate;
	}

	public void updateMinimumRate(BigDecimal minimumRate) {
		this.minimumRate = minimumRate;
	}

	public PayType getPayType() {
		return payType;
	}

	public BigDecimal getMinimumRate() {
		return minimumRate;
	}
}
