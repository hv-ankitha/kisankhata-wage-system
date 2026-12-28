package com.kisankhata.service;
import com.kisankhata.entity.Farm;
import com.kisankhata.entity.Field;
import com.kisankhata.entity.Job;
import com.kisankhata.entity.PayType;
import com.kisankhata.entity.Worker;
import com.kisankhata.entity.WorkLog;
import com.kisankhata.repository.FieldRepository;
import com.kisankhata.repository.JobRepository;
import com.kisankhata.repository.WorkerRepository;
import com.kisankhata.repository.WorkLogRepository;
import com.kisankhata.repository.WageRateFloorRepository;
import com.kisankhata.entity.WageRateFloor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WorkLogServiceTest {

	@Mock
	private WorkerRepository workerRepository;

	@Mock
	private WorkLogRepository workLogRepository;

	@Mock
	private FieldRepository fieldRepository;

	@Mock
	private JobRepository jobRepository;

	@Mock
	private WageRateFloorRepository wageRateFloorRepository;

	private WorkLogService workLogService;
	private Worker worker;
	private Field field;
	private Job job;

	@BeforeEach
	void setUp() {
		workLogService = new WorkLogService(
				workerRepository,
				workLogRepository,
				fieldRepository,
				jobRepository,
				new WageCalculator());
		worker = new Worker("Asha", "9000000001");
		Farm farm = new Farm("North Farm", "Village");
		field = new Field(
				farm,
				"Field 1",
				new BigDecimal("2.500"),
				"Maize");
		job = new Job(farm, "Harvest", null);
	}

	@Test
	void recordsWorkAgainstTheRequestedField() {
		when(workerRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(worker));
		when(fieldRepository.findById(3L)).thenReturn(Optional.of(field));
		when(jobRepository.findById(2L)).thenReturn(Optional.of(job));
		when(workLogRepository.save(any(WorkLog.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		WorkLog workLog = workLogService.record(
				1L,
				3L,
				2L,
				LocalDate.now(),
				PayType.DAILY,
				BigDecimal.ONE,
				new BigDecimal("100.00"),
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				null);

		assertSame(field, workLog.getField());
		assertSame(job, workLog.getJob());
		assertEquals(new BigDecimal("100.00"), workLog.getNetPay());
	}

	@Test
	void calculatesAndStoresHourlyOvertimeFromTotalHours() {
		Job hourlyJob = new Job(field.getFarm(), "Irrigation", null, PayType.HOURLY,
				new BigDecimal("60"), false, BigDecimal.ZERO);
		when(workerRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(worker));
		when(jobRepository.findById(4L)).thenReturn(Optional.of(hourlyJob));
		when(workLogRepository.save(any(WorkLog.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		WorkLog workLog = workLogService.record(
				1L, null, 4L, LocalDate.now(), PayType.DAILY,
				new BigDecimal("10"), new BigDecimal("100"),
				BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null);

		assertEquals(PayType.HOURLY, workLog.getPayType());
		assertEquals(new BigDecimal("10"), workLog.getQuantity());
		assertEquals(new BigDecimal("2"), workLog.getOvertimeHours());
		assertEquals(new BigDecimal("90.00"), workLog.getOvertimeRate());
		assertEquals(new BigDecimal("660.00"), workLog.getGrossPay());
	}

	@Test
	void splitsContractAmountAcrossSelectedWorkersAndKeepsTotalCents() {
		Job contractJob = new Job(field.getFarm(), "Shared harvest", null, PayType.CONTRACT,
				new BigDecimal("500.00"), false, BigDecimal.ZERO);
		when(workerRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(worker));
		when(workerRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(new Worker("Bala", "9000000002")));
		when(jobRepository.findById(7L)).thenReturn(Optional.of(contractJob));
		when(workLogRepository.save(any(WorkLog.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		List<WorkLog> entries = workLogService.recordContract(
				List.of(1L, 2L), null, 7L, LocalDate.now(), new BigDecimal("10.01"), "Harvest task");

		assertEquals(2, entries.size());
		assertEquals(new BigDecimal("5.01"), entries.get(0).getGrossPay());
		assertEquals(new BigDecimal("5.00"), entries.get(1).getGrossPay());
		assertEquals(new BigDecimal("10.01"),
				entries.stream().map(WorkLog::getNetPay).reduce(BigDecimal.ZERO, BigDecimal::add));
		assertEquals(entries.get(0).getContractGroupId(), entries.get(1).getContractGroupId());
	}

	@Test
	void rejectsDuplicateWorkerFieldJobDateEntries() {
		when(workerRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(worker));
		when(workLogRepository.existsDuplicateEntry(1L, null, null, LocalDate.now(), null)).thenReturn(true);

		assertThrows(IllegalArgumentException.class, () -> workLogService.record(
				1L, null, null, LocalDate.now(), PayType.DAILY, BigDecimal.ONE,
				new BigDecimal("100.00"), BigDecimal.ZERO, BigDecimal.ZERO,
				BigDecimal.ZERO, BigDecimal.ZERO, null));
	}

	@Test
	void rejectsRatesBelowConfiguredMinimum() {
		WorkLogService service = new WorkLogService(
				workerRepository, workLogRepository, fieldRepository, jobRepository,
				new WageCalculator(), null, null, wageRateFloorRepository);
		when(workerRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(worker));
		when(wageRateFloorRepository.findById(PayType.DAILY))
				.thenReturn(Optional.of(new WageRateFloor(PayType.DAILY, new BigDecimal("100.00"))));

		assertThrows(IllegalArgumentException.class, () -> service.record(
				1L, null, null, LocalDate.now(), PayType.DAILY, BigDecimal.ONE,
				new BigDecimal("99.99"), BigDecimal.ZERO, BigDecimal.ZERO,
				BigDecimal.ZERO, BigDecimal.ZERO, null));
	}
}
