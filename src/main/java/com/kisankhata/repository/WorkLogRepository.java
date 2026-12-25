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
import java.util.Optional;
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
	@EntityGraph(attributePaths = {"worker", "field", "field.farm", "job"})
	@Query("select workLog from WorkLog workLog where workLog.id = :workLogId")
	Optional<WorkLog> findByIdForUpdate(@Param("workLogId") Long workLogId);

	@EntityGraph(attributePaths = {"worker", "field", "field.farm", "job"})
	@Query("""
			select workLog from WorkLog workLog
			left join workLog.field field
			left join workLog.job job
			where (:workerId is null or workLog.worker.id = :workerId)
				and (:fieldId is null or field.id = :fieldId)
				and (:jobId is null or job.id = :jobId)
				and (:workDate is null or workLog.workDate = :workDate)
				and (:periodStart is null or workLog.workDate >= :periodStart)
				and (:periodEnd is null or workLog.workDate <= :periodEnd)
			order by workLog.workDate desc, workLog.id desc
			""")
	List<WorkLog> search(
			@Param("workerId") Long workerId,
			@Param("fieldId") Long fieldId,
			@Param("jobId") Long jobId,
			@Param("workDate") LocalDate workDate,
			@Param("periodStart") LocalDate periodStart,
			@Param("periodEnd") LocalDate periodEnd);

	@Query("""
			select case when count(workLog.id) > 0 then true else false end
			from WorkLog workLog
			where workLog.worker.id = :workerId
				and workLog.workDate = :workDate
				and ((:fieldId is null and workLog.field is null) or workLog.field.id = :fieldId)
				and ((:jobId is null and workLog.job is null) or workLog.job.id = :jobId)
				and (:ignoreWorkLogId is null or workLog.id <> :ignoreWorkLogId)
			""")
	boolean existsDuplicateEntry(
			@Param("workerId") Long workerId,
			@Param("fieldId") Long fieldId,
			@Param("jobId") Long jobId,
			@Param("workDate") LocalDate workDate,
			@Param("ignoreWorkLogId") Long ignoreWorkLogId);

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
			select count(workLog.id) from WorkLog workLog
			where workLog.workDate between :periodStart and :periodEnd
				and not exists (
					select payout.id from Payout payout
					join payout.workLogs paidWorkLog
					where paidWorkLog.id = workLog.id
				)
			""")
	long countUnpaidInPeriod(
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
