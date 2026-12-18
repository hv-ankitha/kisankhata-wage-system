package com.kisankhata.service;
import com.kisankhata.dto.AuthPrincipal;
import com.kisankhata.entity.AuditLog;
import com.kisankhata.repository.AuditLogRepository;

import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {

	private static final int MAX_RESULTS = 100;

	private final AuditLogRepository auditLogRepository;

	public AuditLogService(AuditLogRepository auditLogRepository) {
		this.auditLogRepository = auditLogRepository;
	}

	@Transactional
	public void record(AuthPrincipal actor, String method, String path, int responseStatus) {
		AuditLog auditLog = new AuditLog(
				actor.userId(),
				actor.username(),
				actor.role().name(),
				method,
				path,
				responseStatus);
		auditLogRepository.save(auditLog);
	}

	@Transactional(readOnly = true)
	public List<AuditLog> latest() {
		return auditLogRepository.findAllByOrderByOccurredAtDesc(PageRequest.of(0, MAX_RESULTS))
				.getContent();
	}
}
