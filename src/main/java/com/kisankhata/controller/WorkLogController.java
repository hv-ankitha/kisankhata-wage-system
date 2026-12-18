package com.kisankhata.controller;
import com.kisankhata.dto.WorkLogRequest;
import com.kisankhata.dto.WorkLogResponse;
import com.kisankhata.entity.PayType;
import com.kisankhata.entity.WorkLog;
import com.kisankhata.service.WorkLogService;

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
@RequestMapping("/api/work-logs")
public class WorkLogController {

	private final WorkLogService workLogService;

	public WorkLogController(WorkLogService workLogService) {
		this.workLogService = workLogService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public WorkLogResponse record(@RequestBody WorkLogRequest request) {
		WorkLog workLog = workLogService.record(
				request.workerId(),
				request.fieldId(),
				request.jobId(),
				request.workDate(),
				request.payType(),
				request.quantity(),
				request.ratePerUnit(),
				request.overtimeHours(),
				request.overtimeRate(),
				request.allowance(),
				request.deduction(),
				request.notes());
		return WorkLogResponse.from(workLog);
	}

	@GetMapping
	public List<WorkLogResponse> list(@RequestParam(required = false) Long workerId) {
		return workLogService.list(workerId).stream().map(WorkLogResponse::from).toList();
	}
}
