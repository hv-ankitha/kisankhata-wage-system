package com.kisankhata.service;
import com.kisankhata.entity.Advance;
import com.kisankhata.entity.Worker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class AdvanceRecoveryCalculatorTest {

	private final AdvanceRecoveryCalculator calculator = new AdvanceRecoveryCalculator();

	@Test
	void recoversAdvancesOldestFirstAndCarriesRemainingBalance() {
		Worker worker = new Worker("Asha", "9000000001");
		Advance firstAdvance = new Advance(worker, LocalDate.now().minusDays(2), new BigDecimal("50.00"), null);
		Advance secondAdvance = new Advance(worker, LocalDate.now().minusDays(1), new BigDecimal("80.00"), null);

		BigDecimal recovered = calculator.recover(
				new BigDecimal("100.00"),
				List.of(firstAdvance, secondAdvance));

		assertEquals(new BigDecimal("100.00"), recovered);
		assertEquals(new BigDecimal("0.00"), firstAdvance.getOutstandingBalance());
		assertEquals(new BigDecimal("30.00"), secondAdvance.getOutstandingBalance());
	}

	@Test
	void doesNotRecoverMoreThanAvailableWages() {
		Advance advance = new Advance(
				new Worker("Asha", "9000000001"),
				LocalDate.now().minusDays(1),
				new BigDecimal("80.00"),
				null);

		BigDecimal recovered = calculator.recover(new BigDecimal("25.00"), List.of(advance));

		assertEquals(new BigDecimal("25.00"), recovered);
		assertEquals(new BigDecimal("55.00"), advance.getOutstandingBalance());
	}
}
