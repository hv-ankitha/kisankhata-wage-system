package com.kisankhata.controller;
import com.kisankhata.dto.FarmRequest;
import com.kisankhata.dto.FarmResponse;
import com.kisankhata.service.FarmService;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/farms")
public class FarmController {

	private final FarmService farmService;

	public FarmController(FarmService farmService) {
		this.farmService = farmService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public FarmResponse create(@RequestBody FarmRequest request) {
		return FarmResponse.from(farmService.create(request.name(), request.location()));
	}

	@GetMapping
	public List<FarmResponse> list() {
		return farmService.list().stream().map(FarmResponse::from).toList();
	}

	@PutMapping("/{farmId}")
	public FarmResponse update(@PathVariable Long farmId, @RequestBody FarmRequest request) {
		return FarmResponse.from(farmService.update(farmId, request.name(), request.location()));
	}
}
