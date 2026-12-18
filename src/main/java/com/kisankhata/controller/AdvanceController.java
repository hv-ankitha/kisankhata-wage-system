package com.kisankhata.controller;
import com.kisankhata.dto.AdvanceRequest;
import com.kisankhata.dto.AdvanceResponse;
import com.kisankhata.entity.Advance;
import com.kisankhata.service.AdvanceService;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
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
	public AdvanceResponse grant(@RequestBody AdvanceRequest request) {
		Advance advance = advanceService.grant(
				request.workerId(), request.grantedDate(), request.amount(), request.notes());
		return AdvanceResponse.from(advance);
	}

	@GetMapping
	public List<AdvanceResponse> list(@RequestParam(required = false) Long workerId) {
		return advanceService.list(workerId).stream().map(AdvanceResponse::from).toList();
	}
}
