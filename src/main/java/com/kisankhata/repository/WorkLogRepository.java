package com.kisankhata.repository;
import com.kisankhata.dto.WorkerPayrollTotals;
import com.kisankhata.entity.Farm;
import com.kisankhata.entity.Field;
import com.kisankhata.entity.Job;
import com.kisankhata.entity.Payout;
import com.kisankhata.entity.Worker;
import com.kisankhata.entity.WorkLog;

import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkLogRepository extends JpaRepository<WorkLog, Long> {

	@EntityGraph(attributePaths = {"worker", "field", "field.farm", "job"})
	List<WorkLog> findAll();

	@EntityGraph(attributePaths = {"worker", "field", "field.farm", "job"})
	List<WorkLog> findAllByWorker_IdOrderByWorkDateDesc(Long workerId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			select workLog from WorkLog workLog
			where workLog.worker.id = :workerId
				and workLog.workDate between :periodStart and :periodEnd
				and not exists (
					select payout.id from Payout payout
					join payout.workLogs paidWorkLog
					where paidWorkLog.id = workLog.id
				)
			order by workLog.workDate, workLog.id
			""")
	List<WorkLog> findUnpaidForUpdate(
			@Param("workerId") Long workerId,
			@Param("periodStart") LocalDate periodStart,
			@Param("periodEnd") LocalDate periodEnd);

	@Query("""
			select coalesce(sum(workLog.grossPay), 0.00)
			from WorkLog workLog
			where workLog.field.farm.id = :farmId
				and workLog.workDate between :periodStart and :periodEnd
			""")
	BigDecimal sumGrossPayByFarmAndPeriod(
			@Param("farmId") Long farmId,
			@Param("periodStart") LocalDate periodStart,
			@Param("periodEnd") LocalDate periodEnd);

	@Query("""
			select worker.id as workerId,
				worker.fullName as workerName,
				count(workLog.id) as workLogCount,
				sum(workLog.grossPay) as grossPay,
				sum(workLog.deduction) as deductions,
				sum(workLog.netPay) as netPay
			from WorkLog workLog
			join workLog.worker worker
			left join workLog.field field
			where workLog.workDate between :periodStart and :periodEnd
				and (:farmId is null or field.farm.id = :farmId)
			group by worker.id, worker.fullName
			order by worker.fullName
			""")
	List<WorkerPayrollTotals> summarizePayrollByWorker(
			@Param("periodStart") LocalDate periodStart,
			@Param("periodEnd") LocalDate periodEnd,
			@Param("farmId") Long farmId);
}
