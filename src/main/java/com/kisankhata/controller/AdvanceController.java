package com.kisankhata.controller;
import com.kisankhata.dto.AdvanceRequest;
import com.kisankhata.dto.AdvanceResponse;
import com.kisankhata.dto.AdvanceDecisionRequest;
import com.kisankhata.config.AuthWebConfiguration;
import com.kisankhata.dto.AuthPrincipal;
import com.kisankhata.entity.Advance;
import com.kisankhata.service.AdvanceService;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/advances")
public class AdvanceController {

	private final AdvanceService advanceService;

	public AdvanceController(AdvanceService advanceService) {
		this.advanceService = advanceService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public AdvanceResponse requestAdvance(HttpServletRequest httpRequest, @RequestBody AdvanceRequest request) {
		AuthPrincipal actor = (AuthPrincipal) httpRequest.getAttribute(AuthWebConfiguration.PRINCIPAL_ATTRIBUTE);
		if (actor.role() == com.kisankhata.entity.UserRole.WORKER
				&& !Objects.equals(actor.workerId(), request.workerId())) {
			throw new com.kisankhata.exception.AuthException(
					403, "Workers can only request advances for their own account");
		}
		Advance advance = advanceService.request(
				request.workerId(), request.grantedDate(), request.amount(), request.notes(), actor.userId());
		return AdvanceResponse.from(advance);
	}

	@GetMapping
	public List<AdvanceResponse> list(@RequestParam(required = false) Long workerId) {
		return advanceService.list(workerId).stream().map(AdvanceResponse::from).toList();
	}

	@PatchMapping("/{advanceId}/decision")
	public AdvanceResponse decide(
			HttpServletRequest httpRequest,
			@PathVariable Long advanceId,
			@RequestBody AdvanceDecisionRequest request) {
		AuthPrincipal actor = (AuthPrincipal) httpRequest.getAttribute(AuthWebConfiguration.PRINCIPAL_ATTRIBUTE);
		return AdvanceResponse.from(advanceService.decide(
				advanceId, request.approved(), request.note(), actor.userId()));
	}
}
