package com.kisankhata.controller;
import com.kisankhata.dto.BudgetRequest;
import com.kisankhata.dto.BudgetResponse;
import com.kisankhata.dto.BudgetStatus;
import com.kisankhata.dto.BudgetUpdateRequest;
import com.kisankhata.service.BudgetService;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

	private final BudgetService budgetService;

	public BudgetController(BudgetService budgetService) {
		this.budgetService = budgetService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public BudgetResponse create(@RequestBody BudgetRequest request) {
		BudgetStatus status = budgetService.create(
				request.farmId(),
				request.periodStart(),
				request.periodEnd(),
				request.allocatedAmount());
		return BudgetResponse.from(status);
	}

	@PutMapping("/{budgetId}")
	public BudgetResponse update(
			@PathVariable Long budgetId,
			@RequestBody BudgetUpdateRequest request) {
		return BudgetResponse.from(budgetService.update(budgetId, request.allocatedAmount()));
	}

	@GetMapping
	public List<BudgetResponse> list(@RequestParam(required = false) Long farmId) {
		return budgetService.list(farmId).stream().map(BudgetResponse::from).toList();
	}
}
