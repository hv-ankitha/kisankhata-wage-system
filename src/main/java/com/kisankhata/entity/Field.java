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

@Entity
@Table(
		name = "farm_fields",
		uniqueConstraints = @UniqueConstraint(
				name = "uk_farm_fields_farm_name",
				columnNames = {"farm_id", "name"}))
public class Field {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "farm_id", nullable = false)
	private Farm farm;

	@Column(nullable = false, length = 120)
	private String name;

	@Column(name = "area_acres", nullable = false, precision = 10, scale = 3)
	private BigDecimal areaAcres;

	@Column(name = "crop_name", length = 120)
	private String cropName;

	protected Field() {
	}

	public Field(Farm farm, String name, BigDecimal areaAcres, String cropName) {
		this.farm = farm;
		this.name = name;
		this.areaAcres = areaAcres;
		this.cropName = cropName;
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

	public BigDecimal getAreaAcres() {
		return areaAcres;
	}

	public String getCropName() {
		return cropName;
	}

	public void update(Farm farm, String name, BigDecimal areaAcres, String cropName) {
		this.farm = farm;
		this.name = name;
		this.areaAcres = areaAcres;
		this.cropName = cropName;
	}
}
