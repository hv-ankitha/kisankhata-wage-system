package com.kisankhata.dto;
import com.kisankhata.entity.Field;

import java.math.BigDecimal;

public record FieldResponse(
		Long id,
		Long farmId,
		String name,
		BigDecimal areaAcres,
		String cropName) {

	public static FieldResponse from(Field field) {
		return new FieldResponse(
				field.getId(),
				field.getFarm().getId(),
				field.getName(),
				field.getAreaAcres(),
				field.getCropName());
	}
}
