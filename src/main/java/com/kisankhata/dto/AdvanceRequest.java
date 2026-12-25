package com.kisankhata.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AdvanceRequest(Long workerId, LocalDate grantedDate, BigDecimal amount, String notes) {
}
