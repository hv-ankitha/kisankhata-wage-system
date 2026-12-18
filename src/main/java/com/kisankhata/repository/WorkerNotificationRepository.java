package com.kisankhata.repository;
import com.kisankhata.entity.Worker;
import com.kisankhata.entity.WorkerNotification;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

public interface WorkerNotificationRepository extends JpaRepository<WorkerNotification, Long> {

	@EntityGraph(attributePaths = "worker")
	List<WorkerNotification> findAllByWorker_IdOrderByCreatedAtDesc(Long workerId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			select notification from WorkerNotification notification
			where notification.id = :notificationId
				and notification.worker.id = :workerId
			""")
	Optional<WorkerNotification> findForWorkerForUpdate(
			@Param("notificationId") Long notificationId,
			@Param("workerId") Long workerId);
}
