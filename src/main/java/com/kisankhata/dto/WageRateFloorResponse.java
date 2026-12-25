package com.kisankhata.dto;

import com.kisankhata.entity.WageRateFloor;
import java.math.BigDecimal;

public record WageRateFloorResponse(String payType, BigDecimal minimumRate) {

	public static WageRateFloorResponse from(WageRateFloor floor) {
		return new WageRateFloorResponse(floor.getPayType().name(), floor.getMinimumRate());
	}
}
