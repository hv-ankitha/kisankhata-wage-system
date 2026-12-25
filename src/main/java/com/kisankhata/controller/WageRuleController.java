package com.kisankhata.controller;

import com.kisankhata.dto.WageRateFloorRequest;
import com.kisankhata.dto.WageRateFloorResponse;
import com.kisankhata.service.WageRuleService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wage-rules")
public class WageRuleController {

	private final WageRuleService wageRuleService;

	public WageRuleController(WageRuleService wageRuleService) {
		this.wageRuleService = wageRuleService;
	}

	@GetMapping
	public List<WageRateFloorResponse> list() {
		return wageRuleService.list().stream().map(WageRateFloorResponse::from).toList();
	}

	@PutMapping
	public WageRateFloorResponse update(@RequestBody WageRateFloorRequest request) {
		return WageRateFloorResponse.from(wageRuleService.update(request.payType(), request.minimumRate()));
	}
}
