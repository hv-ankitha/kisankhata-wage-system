package com.kisankhata.service;

import com.kisankhata.entity.Farm;
import com.kisankhata.entity.FarmBudget;
import com.kisankhata.repository.FarmBudgetRepository;
import com.kisankhata.repository.FarmRepository;
import com.kisankhata.repository.WorkLogRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

	@Mock
	private FarmRepository farmRepository;

	@Mock
	private FarmBudgetRepository farmBudgetRepository;

	@Mock
	private WorkLogRepository workLogRepository;

	private BudgetService budgetService;

	@BeforeEach
	void setUp() {
		budgetService = new BudgetService(farmRepository, farmBudgetRepository, workLogRepository);
	}

	@Test
	void updatesAllocationAndReturnsRefreshedBudgetStatus() {
		LocalDate start = LocalDate.of(2025, 1, 1);
		LocalDate end = LocalDate.of(2025, 1, 31);
		FarmBudget budget = new FarmBudget(
				new Farm("North Farm", "Village"),
				start,
				end,
				new BigDecimal("1000.00"));
		when(farmBudgetRepository.findById(5L)).thenReturn(Optional.of(budget));
		when(workLogRepository.sumGrossPayByFarmAndPeriod(null, start, end))
				.thenReturn(new BigDecimal("250.00"));

		var result = budgetService.update(5L, new BigDecimal("1250.005"));

		assertEquals(new BigDecimal("1250.01"), result.allocatedAmount());
		assertEquals(new BigDecimal("250.00"), result.spentAmount());
		assertEquals(new BigDecimal("1000.01"), result.remainingAmount());
	}

	@Test
	void rejectsMissingOrNonPositiveUpdatedAllocation() {
		assertThrows(IllegalArgumentException.class,
				() -> budgetService.update(5L, BigDecimal.ZERO));
		assertThrows(IllegalArgumentException.class,
				() -> budgetService.update(5L, null));
	}

	@Test
	void reportsUnknownBudgetId() {
		when(farmBudgetRepository.findById(5L)).thenReturn(Optional.empty());

		assertThrows(EntityNotFoundException.class,
				() -> budgetService.update(5L, new BigDecimal("500")));
	}
}
