package com.kisankhata.service;
import com.kisankhata.dto.BudgetStatus;
import com.kisankhata.entity.Farm;
import com.kisankhata.entity.FarmBudget;
import com.kisankhata.repository.FarmBudgetRepository;
import com.kisankhata.repository.FarmRepository;
import com.kisankhata.repository.WorkLogRepository;

import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BudgetService {

	private final FarmRepository farmRepository;
	private final FarmBudgetRepository farmBudgetRepository;
	private final WorkLogRepository workLogRepository;

	public BudgetService(
			FarmRepository farmRepository,
			FarmBudgetRepository farmBudgetRepository,
			WorkLogRepository workLogRepository) {
		this.farmRepository = farmRepository;
		this.farmBudgetRepository = farmBudgetRepository;
		this.workLogRepository = workLogRepository;
	}

	@Transactional
	public BudgetStatus create(
			Long farmId,
			LocalDate periodStart,
			LocalDate periodEnd,
			BigDecimal allocatedAmount) {
		requireFarmId(farmId);
		validatePeriod(periodStart, periodEnd);
		BigDecimal roundedAmount = validatedAllocatedAmount(allocatedAmount);

		Farm farm = farmRepository.findById(farmId)
				.orElseThrow(() -> new EntityNotFoundException("Farm not found: " + farmId));
		FarmBudget budget = farmBudgetRepository.save(
				new FarmBudget(farm, periodStart, periodEnd, roundedAmount));
		return statusFor(budget);
	}

	@Transactional
	public BudgetStatus update(Long budgetId, BigDecimal allocatedAmount) {
		if (budgetId == null || budgetId <= 0) {
			throw new IllegalArgumentException("budgetId must be greater than zero");
		}
		BigDecimal roundedAmount = validatedAllocatedAmount(allocatedAmount);
		FarmBudget budget = farmBudgetRepository.findById(budgetId)
				.orElseThrow(() -> new EntityNotFoundException("Budget not found: " + budgetId));
		budget.updateAllocatedAmount(roundedAmount);
		return statusFor(budget);
	}

	@Transactional(readOnly = true)
	public List<BudgetStatus> list(Long farmId) {
		if (farmId != null) {
			requireFarmId(farmId);
			if (!farmRepository.existsById(farmId)) {
				throw new EntityNotFoundException("Farm not found: " + farmId);
			}
		}
		List<FarmBudget> budgets = farmId == null
				? farmBudgetRepository.findAll()
				: farmBudgetRepository.findAllByFarm_IdOrderByPeriodStartDesc(farmId);
		return budgets.stream().map(this::statusFor).toList();
	}

	private BudgetStatus statusFor(FarmBudget budget) {
		BigDecimal spentAmount = workLogRepository.sumGrossPayByFarmAndPeriod(
				budget.getFarm().getId(), budget.getPeriodStart(), budget.getPeriodEnd());
		return BudgetStatus.from(budget, spentAmount);
	}

	private void validatePeriod(LocalDate periodStart, LocalDate periodEnd) {
		if (periodStart == null || periodEnd == null) {
			throw new IllegalArgumentException("periodStart and periodEnd are required");
		}
		if (periodStart.isAfter(periodEnd)) {
			throw new IllegalArgumentException("periodStart cannot be after periodEnd");
		}
	}

	private BigDecimal validatedAllocatedAmount(BigDecimal allocatedAmount) {
		if (allocatedAmount == null || allocatedAmount.signum() <= 0) {
			throw new IllegalArgumentException("allocatedAmount must be greater than zero");
		}
		BigDecimal roundedAmount = allocatedAmount.setScale(2, RoundingMode.HALF_UP);
		if (roundedAmount.signum() <= 0) {
			throw new IllegalArgumentException("allocatedAmount must be at least 0.01");
		}
		return roundedAmount;
	}

	private void requireFarmId(Long farmId) {
		if (farmId == null || farmId <= 0) {
			throw new IllegalArgumentException("farmId must be greater than zero");
		}
	}
}
