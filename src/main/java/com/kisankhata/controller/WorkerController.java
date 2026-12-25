package com.kisankhata.controller;
import com.kisankhata.dto.WorkerRequest;
import com.kisankhata.dto.WorkerResponse;
import com.kisankhata.entity.Worker;
import com.kisankhata.service.WorkerService;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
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
		Worker worker = workerService.register(
				request.fullName(), request.phone(), request.village(), request.joiningDate(),
				request.defaultPayType(), request.defaultRate(), request.advanceLimit());
		return WorkerResponse.from(worker);
	}

	@PutMapping("/{workerId}")
	public WorkerResponse update(@PathVariable Long workerId, @RequestBody WorkerRequest request) {
		return WorkerResponse.from(workerService.update(
				workerId, request.fullName(), request.phone(), request.village(), request.joiningDate(),
				request.defaultPayType(), request.defaultRate(), request.advanceLimit()));
	}

	@PatchMapping("/{workerId}/deactivate")
	public WorkerResponse deactivate(@PathVariable Long workerId) {
		return WorkerResponse.from(workerService.deactivate(workerId));
	}

	@GetMapping
	public List<WorkerResponse> list() {
		return workerService.list().stream().map(WorkerResponse::from).toList();
	}
}
