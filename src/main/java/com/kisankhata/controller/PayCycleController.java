package com.kisankhata.controller;

import com.kisankhata.config.AuthWebConfiguration;
import com.kisankhata.dto.AuthPrincipal;
import com.kisankhata.dto.PayCycleRequest;
import com.kisankhata.dto.PayCycleResponse;
import com.kisankhata.dto.PayCycleSummaryResponse;
import com.kisankhata.entity.PayCycle;
import com.kisankhata.service.PayCycleService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pay-cycles")
public class PayCycleController {

	private final PayCycleService payCycleService;

	public PayCycleController(PayCycleService payCycleService) {
		this.payCycleService = payCycleService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PayCycleResponse create(HttpServletRequest request, @RequestBody PayCycleRequest body) {
		AuthPrincipal actor = (AuthPrincipal) request.getAttribute(AuthWebConfiguration.PRINCIPAL_ATTRIBUTE);
		PayCycle cycle = payCycleService.create(
				body.name(), body.type(), body.periodStart(), body.periodEnd(), actor.userId());
		return PayCycleResponse.from(cycle);
	}

	@GetMapping
	public List<PayCycleResponse> list() {
		return payCycleService.list().stream().map(PayCycleResponse::from).toList();
	}

	@GetMapping("/{cycleId}/summary")
	public PayCycleSummaryResponse summary(@PathVariable Long cycleId) {
		return payCycleService.summary(cycleId);
	}

	@PatchMapping("/{cycleId}/close")
	public PayCycleResponse close(HttpServletRequest request, @PathVariable Long cycleId) {
		AuthPrincipal actor = (AuthPrincipal) request.getAttribute(AuthWebConfiguration.PRINCIPAL_ATTRIBUTE);
		return PayCycleResponse.from(payCycleService.close(cycleId, actor.userId()));
	}
}
