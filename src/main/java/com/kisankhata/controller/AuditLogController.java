package com.kisankhata.controller;
import com.kisankhata.dto.AuditLogResponse;
import com.kisankhata.service.AuditLogService;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

	private final AuditLogService auditLogService;

	public AuditLogController(AuditLogService auditLogService) {
		this.auditLogService = auditLogService;
	}

	@GetMapping
	public List<AuditLogResponse> latest() {
		return auditLogService.latest().stream().map(AuditLogResponse::from).toList();
	}
}
