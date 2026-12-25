package com.kisankhata.controller;
import com.kisankhata.dto.FieldRequest;
import com.kisankhata.dto.FieldResponse;
import com.kisankhata.entity.Field;
import com.kisankhata.service.FieldService;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fields")
public class FieldController {

	private final FieldService fieldService;

	public FieldController(FieldService fieldService) {
		this.fieldService = fieldService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public FieldResponse create(@RequestBody FieldRequest request) {
		Field field = fieldService.create(
				request.farmId(), request.name(), request.areaAcres(), request.cropName());
		return FieldResponse.from(field);
	}

	@PutMapping("/{fieldId}")
	public FieldResponse update(@PathVariable Long fieldId, @RequestBody FieldRequest request) {
		return FieldResponse.from(fieldService.update(
				fieldId, request.farmId(), request.name(), request.areaAcres(), request.cropName()));
	}

	@GetMapping
	public List<FieldResponse> list(@RequestParam(required = false) Long farmId) {
		return fieldService.list(farmId).stream().map(FieldResponse::from).toList();
	}
}
