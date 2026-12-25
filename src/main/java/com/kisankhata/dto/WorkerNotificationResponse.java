package com.kisankhata.dto;
import com.kisankhata.entity.WorkerNotification;

import java.time.LocalDateTime;

public record WorkerNotificationResponse(
		Long id,
		Long workerId,
		String title,
		String message,
		LocalDateTime createdAt,
		LocalDateTime readAt) {

	public static WorkerNotificationResponse from(WorkerNotification notification) {
		return new WorkerNotificationResponse(
				notification.getId(),
				notification.getWorker().getId(),
				notification.getTitle(),
				notification.getMessage(),
				notification.getCreatedAt(),
				notification.getReadAt());
	}
}
