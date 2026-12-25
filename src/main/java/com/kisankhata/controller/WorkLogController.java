package com.kisankhata.controller;
import com.kisankhata.dto.WorkLogRequest;
import com.kisankhata.dto.WorkLogResponse;
import com.kisankhata.dto.ContractWorkLogRequest;
import com.kisankhata.entity.PayType;
import com.kisankhata.entity.WorkLog;
import com.kisankhata.service.WorkLogService;

import java.util.List;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
				request.notes(),
				request.deductionReason());
		return WorkLogResponse.from(workLog);
	}

	@PostMapping("/contracts")
	@ResponseStatus(HttpStatus.CREATED)
	public List<WorkLogResponse> recordContract(@RequestBody ContractWorkLogRequest request) {
		return workLogService.recordContract(
				request.workerIds(), request.fieldId(), request.jobId(), request.workDate(),
				request.totalAmount(), request.notes()).stream().map(WorkLogResponse::from).toList();
	}

	@PutMapping("/{workLogId}")
	public WorkLogResponse update(
			@PathVariable Long workLogId,
			@RequestBody WorkLogRequest request) {
		return WorkLogResponse.from(workLogService.update(
				workLogId,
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
				request.notes(),
				request.deductionReason()));
	}

	@DeleteMapping("/{workLogId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void cancel(@PathVariable Long workLogId) {
		workLogService.cancel(workLogId);
	}

	@GetMapping
	public List<WorkLogResponse> list(
			@RequestParam(required = false) Long workerId,
			@RequestParam(required = false) Long fieldId,
			@RequestParam(required = false) Long jobId,
			@RequestParam(required = false) LocalDate workDate,
			@RequestParam(required = false) LocalDate periodStart,
			@RequestParam(required = false) LocalDate periodEnd) {
		return workLogService.search(workerId, fieldId, jobId, workDate, periodStart, periodEnd)
				.stream().map(WorkLogResponse::from).toList();
	}
}
