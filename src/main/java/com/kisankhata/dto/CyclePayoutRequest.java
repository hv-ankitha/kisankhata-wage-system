package com.kisankhata.dto;

import com.kisankhata.entity.PaymentMode;

public record CyclePayoutRequest(Long workerId, PaymentMode paymentMode) {
}
