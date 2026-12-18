package com.kisankhata.repository;
import com.kisankhata.entity.Advance;
import com.kisankhata.entity.Worker;

import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface AdvanceRepository extends JpaRepository<Advance, Long> {

	@EntityGraph(attributePaths = "worker")
	List<Advance> findAll();

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	List<Advance> findByWorker_IdAndOutstandingBalanceGreaterThanOrderByGrantedDateAscIdAsc(
			Long workerId, BigDecimal minimumBalance);

	@EntityGraph(attributePaths = "worker")
	List<Advance> findAllByWorker_IdOrderByGrantedDateDesc(Long workerId);
}
