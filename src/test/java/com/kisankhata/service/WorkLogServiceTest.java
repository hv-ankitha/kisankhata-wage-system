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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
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
}
