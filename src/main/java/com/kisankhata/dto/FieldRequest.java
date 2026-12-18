package com.kisankhata.dto;

import java.math.BigDecimal;

public record FieldRequest(Long farmId, String name, BigDecimal areaAcres, String cropName) {
}
