package com.kisankhata.controller;
import com.kisankhata.dto.JobRequest;
import com.kisankhata.dto.JobResponse;
import com.kisankhata.entity.Job;
import com.kisankhata.service.JobService;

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
@RequestMapping("/api/jobs")
public class JobController {

	private final JobService jobService;

	public JobController(JobService jobService) {
		this.jobService = jobService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public JobResponse create(@RequestBody JobRequest request) {
		Job job = jobService.create(request.farmId(), request.name(), request.description());
		return JobResponse.from(job);
	}

	@GetMapping
	public List<JobResponse> list(@RequestParam(required = false) Long farmId) {
		return jobService.list(farmId).stream().map(JobResponse::from).toList();
	}
}
