package com.kisankhata.dto;
import com.kisankhata.entity.AuditLog;

import java.time.LocalDateTime;

public record AuditLogResponse(
		Long id,
		Long actorUserId,
		String actorUsername,
		String actorRole,
		String httpMethod,
		String requestPath,
		int responseStatus,
		LocalDateTime occurredAt) {

	public static AuditLogResponse from(AuditLog auditLog) {
		return new AuditLogResponse(
				auditLog.getId(),
				auditLog.getActorUserId(),
				auditLog.getActorUsername(),
				auditLog.getActorRole(),
				auditLog.getHttpMethod(),
				auditLog.getRequestPath(),
				auditLog.getResponseStatus(),
				auditLog.getOccurredAt());
	}
}
