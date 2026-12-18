package com.kisankhata.controller;
import com.kisankhata.dto.WorkerNotificationResponse;
import com.kisankhata.entity.WorkerNotification;
import com.kisankhata.service.NotificationService;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

	private final NotificationService notificationService;

	public NotificationController(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@GetMapping
	public List<WorkerNotificationResponse> list(@RequestParam Long workerId) {
		return notificationService.list(workerId).stream()
				.map(WorkerNotificationResponse::from)
				.toList();
	}

	@PatchMapping("/{notificationId}/read")
	@ResponseStatus(HttpStatus.OK)
	public WorkerNotificationResponse markRead(
			@PathVariable Long notificationId,
			@RequestParam Long workerId) {
		WorkerNotification notification = notificationService.markRead(workerId, notificationId);
		return WorkerNotificationResponse.from(notification);
	}
}
