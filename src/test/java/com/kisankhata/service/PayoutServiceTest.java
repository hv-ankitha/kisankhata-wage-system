package com.kisankhata.service;
import com.kisankhata.entity.Advance;
import com.kisankhata.entity.Payout;
import com.kisankhata.entity.PayType;
import com.kisankhata.entity.WageBreakdown;
import com.kisankhata.entity.Worker;
import com.kisankhata.entity.WorkLog;
import com.kisankhata.repository.AdvanceRepository;
import com.kisankhata.repository.PayoutRepository;
import com.kisankhata.repository.WorkerRepository;
import com.kisankhata.repository.WorkLogRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PayoutServiceTest {

	private static final Long WORKER_ID = 42L;
	private static final LocalDate PERIOD_START = LocalDate.now().minusDays(7);
	private static final LocalDate PERIOD_END = LocalDate.now().minusDays(1);

	@Mock
	private WorkerRepository workerRepository;

	@Mock
	private WorkLogRepository workLogRepository;

	@Mock
	private AdvanceRepository advanceRepository;

	@Mock
	private PayoutRepository payoutRepository;

	@Mock
	private AdvanceRecoveryCalculator advanceRecoveryCalculator;

	@Mock
	private NotificationService notificationService;

	private PayoutService payoutService;
	private Worker worker;
	private List<WorkLog> workLogs;
	private List<Advance> advances;

	@BeforeEach
	void setUp() {
		payoutService = new PayoutService(
				workerRepository,
				workLogRepository,
				advanceRepository,
				payoutRepository,
				advanceRecoveryCalculator,
				notificationService);
		worker = new Worker("Asha", "9000000001");
		workLogs = List.of(
				workLog("100.00", "10.00", "90.00"),
				workLog("50.00", "0.00", "50.00"));
		advances = List.of(new Advance(worker, PERIOD_START, new BigDecimal("30.00"), null));
	}

	@Test
	void settlesUnpaidWorkAndAppliesAdvanceRecovery() {
		when(workerRepository.findByIdForUpdate(WORKER_ID)).thenReturn(Optional.of(worker));
		when(workLogRepository.findUnpaidForUpdate(WORKER_ID, PERIOD_START, PERIOD_END)).thenReturn(workLogs);
		when(advanceRepository
				.findByWorker_IdAndOutstandingBalanceGreaterThanOrderByGrantedDateAscIdAsc(
						WORKER_ID, BigDecimal.ZERO))
				.thenReturn(advances);
		when(advanceRecoveryCalculator.recover(new BigDecimal("140.00"), advances))
				.thenReturn(new BigDecimal("30.00"));
		when(payoutRepository.save(any(Payout.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		Payout payout = payoutService.settle(WORKER_ID, PERIOD_START, PERIOD_END, LocalDate.now());

		assertEquals(new BigDecimal("150.00"), payout.getGrossPay());
		assertEquals(new BigDecimal("10.00"), payout.getWorkLogDeductions());
		assertEquals(new BigDecimal("140.00"), payout.getNetWages());
		assertEquals(new BigDecimal("30.00"), payout.getAdvanceRecovery());
		assertEquals(new BigDecimal("110.00"), payout.getNetPaid());
		assertEquals(2, payout.getWorkLogs().size());
		verify(advanceRepository).saveAll(advances);
	}

	@Test
	void rejectsASettlementWhenThereAreNoUnpaidWorkLogs() {
		when(workerRepository.findByIdForUpdate(WORKER_ID)).thenReturn(Optional.of(worker));
		when(workLogRepository.findUnpaidForUpdate(WORKER_ID, PERIOD_START, PERIOD_END))
				.thenReturn(List.of());

		assertThrows(
				IllegalArgumentException.class,
				() -> payoutService.settle(WORKER_ID, PERIOD_START, PERIOD_END, LocalDate.now()));
	}

	@Test
	void rejectsSettlementForUnknownWorker() {
		when(workerRepository.findByIdForUpdate(WORKER_ID)).thenReturn(Optional.empty());

		assertThrows(
				EntityNotFoundException.class,
				() -> payoutService.settle(WORKER_ID, PERIOD_START, PERIOD_END, LocalDate.now()));
	}

	private WorkLog workLog(String gross, String deduction, String net) {
		BigDecimal grossPay = new BigDecimal(gross);
		BigDecimal netPay = new BigDecimal(net);
		WageBreakdown breakdown = new WageBreakdown(
				grossPay,
				BigDecimal.ZERO.setScale(2),
				grossPay,
				netPay);
		return new WorkLog(
				worker,
				PERIOD_END,
				PayType.DAILY,
				BigDecimal.ONE,
				grossPay,
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				BigDecimal.ZERO,
				new BigDecimal(deduction),
				breakdown,
				null);
	}
}
