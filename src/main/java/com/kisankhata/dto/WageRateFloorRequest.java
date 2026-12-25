package com.kisankhata.dto;

import com.kisankhata.entity.PayType;
import java.math.BigDecimal;

public record WageRateFloorRequest(PayType payType, BigDecimal minimumRate) {
}
