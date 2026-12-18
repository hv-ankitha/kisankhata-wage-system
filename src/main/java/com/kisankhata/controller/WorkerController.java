package com.kisankhata.controller;
import com.kisankhata.dto.WorkerRequest;
import com.kisankhata.dto.WorkerResponse;
import com.kisankhata.entity.Worker;
import com.kisankhata.service.WorkerService;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workers")
public class WorkerController {

	private final WorkerService workerService;

	public WorkerController(WorkerService workerService) {
		this.workerService = workerService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public WorkerResponse register(@RequestBody WorkerRequest request) {
		Worker worker = workerService.register(request.fullName(), request.phone());
		return WorkerResponse.from(worker);
	}

	@GetMapping
	public List<WorkerResponse> list() {
		return workerService.list().stream().map(WorkerResponse::from).toList();
	}
}
