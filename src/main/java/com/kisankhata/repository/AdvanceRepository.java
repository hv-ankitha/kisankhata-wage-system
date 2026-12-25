package com.kisankhata.repository;
import com.kisankhata.entity.Advance;
import com.kisankhata.entity.Worker;

import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AdvanceRepository extends JpaRepository<Advance, Long> {

	@Override
	@EntityGraph(attributePaths = "worker")
	List<Advance> findAll();

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	List<Advance> findByWorker_IdAndOutstandingBalanceGreaterThanOrderByGrantedDateAscIdAsc(
			Long workerId, BigDecimal minimumBalance);

	@EntityGraph(attributePaths = "worker")
	List<Advance> findAllByWorker_IdOrderByGrantedDateDesc(Long workerId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select advance from Advance advance where advance.id = :advanceId")
	java.util.Optional<Advance> findByIdForUpdate(@Param("advanceId") Long advanceId);
}
