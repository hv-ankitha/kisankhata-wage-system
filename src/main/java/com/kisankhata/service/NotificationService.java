package com.kisankhata.service;
import com.kisankhata.entity.Worker;
import com.kisankhata.entity.WorkerNotification;
import com.kisankhata.repository.WorkerNotificationRepository;
import com.kisankhata.repository.WorkerRepository;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

	private final WorkerRepository workerRepository;
	private final WorkerNotificationRepository notificationRepository;

	public NotificationService(
			WorkerRepository workerRepository,
			WorkerNotificationRepository notificationRepository) {
		this.workerRepository = workerRepository;
		this.notificationRepository = notificationRepository;
	}

	@Transactional
	public WorkerNotification notifyWorker(Long workerId, String title, String message) {
		Worker worker = workerRepository.findById(workerId)
				.orElseThrow(() -> new EntityNotFoundException("Worker not found: " + workerId));
		return notificationRepository.save(new WorkerNotification(worker, title, message));
	}

	@Transactional(readOnly = true)
	public List<WorkerNotification> list(Long workerId) {
		requireWorkerId(workerId);
		if (!workerRepository.existsById(workerId)) {
			throw new EntityNotFoundException("Worker not found: " + workerId);
		}
		return notificationRepository.findAllByWorker_IdOrderByCreatedAtDesc(workerId);
	}

	@Transactional
	public WorkerNotification markRead(Long workerId, Long notificationId) {
		requireWorkerId(workerId);
		if (notificationId == null || notificationId <= 0) {
			throw new IllegalArgumentException("notificationId must be greater than zero");
		}
		WorkerNotification notification = notificationRepository
				.findForWorkerForUpdate(notificationId, workerId)
				.orElseThrow(() -> new EntityNotFoundException("Notification not found: " + notificationId));
		notification.markRead();
		return notification;
	}

	private void requireWorkerId(Long workerId) {
		if (workerId == null || workerId <= 0) {
			throw new IllegalArgumentException("workerId must be greater than zero");
		}
	}
}
