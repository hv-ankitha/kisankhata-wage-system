package com.kisankhata.repository;
import com.kisankhata.entity.Payout;
import com.kisankhata.entity.Worker;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayoutRepository extends JpaRepository<Payout, Long> {

	@EntityGraph(attributePaths = {"worker", "workLogs", "cycle"})
	List<Payout> findAllByWorker_IdOrderByPaidDateDesc(Long workerId);

	@EntityGraph(attributePaths = {"worker", "workLogs", "cycle"})
	List<Payout> findAllByOrderByPaidDateDesc();

	boolean existsByWorkLogs_Id(Long workLogId);
}
