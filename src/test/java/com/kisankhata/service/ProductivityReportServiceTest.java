package com.kisankhata.service;

import com.kisankhata.entity.Job;
import com.kisankhata.entity.PayType;
import com.kisankhata.entity.Worker;
import com.kisankhata.entity.WorkLog;
import com.kisankhata.repository.AdvanceRepository;
import com.kisankhata.repository.FarmRepository;
import com.kisankhata.repository.PayoutRepository;
import com.kisankhata.repository.WorkerRepository;
import com.kisankhata.repository.WorkLogRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductivityReportServiceTest {

	@Mock
	private WorkLogRepository workLogRepository;

	@Mock
	private FarmRepository farmRepository;

	@Mock
	private WorkerRepository workerRepository;

	@Mock
	private AdvanceRepository advanceRepository;

	@Mock
	private PayoutRepository payoutRepository;

	private PayrollReportService reportService;

	@BeforeEach
	void setUp() {
		reportService = new PayrollReportService(
				workLogRepository, farmRepository, workerRepository, advanceRepository, payoutRepository);
	}

	@Test
	void groupsProductivityAndKeepsUnitsSeparate() {
		LocalDate start = LocalDate.of(2025, 1, 1);
		LocalDate end = LocalDate.of(2025, 1, 31);
		Worker asha = worker(1L);
		Worker bala = worker(2L);
		Job job = mock(Job.class);
		when(job.getId()).thenReturn(4L);
		when(job.getName()).thenReturn("Harvest");
		WorkLog hourly = workLog(asha, job, PayType.HOURLY, "10", null);
		WorkLog pieceRate = workLog(bala, job, PayType.PIECE_RATE, "120", null);
		WorkLog contract = workLog(bala, job, PayType.CONTRACT, "1", "contract-1");
		when(workLogRepository.search(null, null, null, null, start, end))
				.thenReturn(List.of(hourly, pieceRate, contract));

		var report = reportService.productivity("JOB", start, end);

		assertEquals("JOB", report.dimension());
		assertEquals(1, report.rows().size());
		var row = report.rows().get(0);
		assertEquals("Harvest", row.name());
		assertEquals(3, row.workLogCount());
		assertEquals(2, row.workerCount());
		assertEquals(new BigDecimal("10.000"), row.hourlyHours());
		assertEquals(new BigDecimal("120.000"), row.pieceRateUnits());
		assertEquals(1, row.contractTasks());
	}

	private Worker worker(Long id) {
		Worker worker = mock(Worker.class);
		when(worker.getId()).thenReturn(id);
		return worker;
	}

	private WorkLog workLog(Worker worker, Job job, PayType payType, String quantity, String contractGroupId) {
		WorkLog workLog = mock(WorkLog.class);
		when(workLog.getWorker()).thenReturn(worker);
		when(workLog.getJob()).thenReturn(job);
		when(workLog.getPayType()).thenReturn(payType);
		if (payType != PayType.CONTRACT) {
			when(workLog.getQuantity()).thenReturn(new BigDecimal(quantity));
		}
		if (payType == PayType.CONTRACT) {
			when(workLog.getContractGroupId()).thenReturn(contractGroupId);
		}
		return workLog;
	}
}
