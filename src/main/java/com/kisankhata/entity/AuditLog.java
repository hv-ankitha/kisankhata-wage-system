package com.kisankhata.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "actor_user_id")
	private Long actorUserId;

	@Column(name = "actor_username", length = 60)
	private String actorUsername;

	@Column(name = "actor_role", length = 20)
	private String actorRole;

	@Column(name = "http_method", nullable = false, length = 10)
	private String httpMethod;

	@Column(name = "request_path", nullable = false, length = 500)
	private String requestPath;

	@Column(name = "response_status", nullable = false)
	private int responseStatus;

	@Column(name = "occurred_at", nullable = false)
	private LocalDateTime occurredAt;

	protected AuditLog() {
	}

	public AuditLog(
			Long actorUserId,
			String actorUsername,
			String actorRole,
			String httpMethod,
			String requestPath,
			int responseStatus) {
		this.actorUserId = actorUserId;
		this.actorUsername = actorUsername;
		this.actorRole = actorRole;
		this.httpMethod = httpMethod;
		this.requestPath = requestPath;
		this.responseStatus = responseStatus;
		this.occurredAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public Long getActorUserId() {
		return actorUserId;
	}

	public String getActorUsername() {
		return actorUsername;
	}

	public String getActorRole() {
		return actorRole;
	}

	public String getHttpMethod() {
		return httpMethod;
	}

	public String getRequestPath() {
		return requestPath;
	}

	public int getResponseStatus() {
		return responseStatus;
	}

	public LocalDateTime getOccurredAt() {
		return occurredAt;
	}
}
