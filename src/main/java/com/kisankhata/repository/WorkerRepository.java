package com.kisankhata.repository;
import com.kisankhata.entity.Worker;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkerRepository extends JpaRepository<Worker, Long> {

	boolean existsByPhoneAndIdNot(String phone, Long workerId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select worker from Worker worker where worker.id = :workerId")
	Optional<Worker> findByIdForUpdate(@Param("workerId") Long workerId);
}
