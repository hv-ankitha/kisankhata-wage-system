package com.kisankhata.service;
import com.kisankhata.entity.Advance;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class AdvanceRecoveryCalculator {

	public BigDecimal recover(BigDecimal availableWages, List<Advance> advances) {
	if (availableWages == null || availableWages.signum() < 0) {
		throw new IllegalArgumentException("availableWages is required and cannot be negative");
	}
	if (advances == null) {
		throw new IllegalArgumentException("advances are required");
	}

		BigDecimal remainingWages = availableWages;
		for (Advance advance : advances) {
			if (remainingWages.signum() == 0) {
				break;
			}

			BigDecimal repayment = remainingWages.min(advance.getOutstandingBalance());
			if (repayment.signum() > 0) {
				advance.repay(repayment);
				remainingWages = remainingWages.subtract(repayment);
			}
		}
		return availableWages.subtract(remainingWages);
	}
}
