package com.kisankhata.repository;

import com.kisankhata.entity.PayCycle;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PayCycleRepository extends JpaRepository<PayCycle, Long> {

	List<PayCycle> findAllByOrderByPeriodStartDescIdDesc();

	boolean existsByPeriodStartLessThanEqualAndPeriodEndGreaterThanEqual(
			LocalDate periodEnd, LocalDate periodStart);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			select cycle from PayCycle cycle
			where cycle.periodStart <= :workDate and cycle.periodEnd >= :workDate
			""")
	List<PayCycle> findCoveringDateForUpdate(@Param("workDate") LocalDate workDate);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select cycle from PayCycle cycle where cycle.id = :cycleId")
	Optional<PayCycle> findByIdForUpdate(@Param("cycleId") Long cycleId);
}
