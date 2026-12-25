package com.kisankhata.controller;
import com.kisankhata.dto.PayoutRequest;
import com.kisankhata.dto.PayoutResponse;
import com.kisankhata.entity.Payout;
import com.kisankhata.service.PayoutService;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payouts")
public class PayoutController {

	private final PayoutService payoutService;

	public PayoutController(PayoutService payoutService) {
		this.payoutService = payoutService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PayoutResponse settle(@RequestBody PayoutRequest request) {
		Payout payout = payoutService.settle(
				request.workerId(),
				request.periodStart(),
				request.periodEnd(),
				request.paidDate(),
				request.paymentMode());
		return PayoutResponse.from(payout);
	}

	@GetMapping
	public List<PayoutResponse> list(@RequestParam(required = false) Long workerId) {
		return payoutService.list(workerId).stream().map(PayoutResponse::from).toList();
	}

	@PostMapping("/cycles/{cycleId}")
	@ResponseStatus(HttpStatus.CREATED)
	public PayoutResponse settleCycle(
			@PathVariable Long cycleId,
			@RequestBody com.kisankhata.dto.CyclePayoutRequest request) {
		return PayoutResponse.from(payoutService.settleForCycle(
				cycleId, request.workerId(), request.paymentMode()));
	}
}
