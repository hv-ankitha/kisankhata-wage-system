package com.kisankhata.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.kisankhata.entity.Advance;
import com.kisankhata.entity.AdvanceStatus;
import com.kisankhata.entity.UserAccount;
import com.kisankhata.entity.UserRole;
import com.kisankhata.entity.Worker;
import com.kisankhata.entity.PayType;
import com.kisankhata.repository.AdvanceRepository;
import com.kisankhata.repository.UserAccountRepository;
import com.kisankhata.repository.WorkerRepository;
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
class AdvanceServiceTest {

	@Mock
	private WorkerRepository workerRepository;

	@Mock
	private AdvanceRepository advanceRepository;

	@Mock
	private NotificationService notificationService;

	@Mock
	private UserAccountRepository userAccountRepository;

	private AdvanceService service;
	private UserAccount owner;
	private Advance advance;

	@BeforeEach
	void setUp() {
		service = new AdvanceService(workerRepository, advanceRepository, notificationService, userAccountRepository);
		owner = new UserAccount("owner", "hash", UserRole.OWNER, null);
		Worker worker = new Worker("Asha", "9000000001", null, LocalDate.now(),
				PayType.DAILY, BigDecimal.ZERO, new BigDecimal("500.00"));
		advance = new Advance(worker, LocalDate.now(), new BigDecimal("250.00"), "Medical", owner);
	}

	@Test
	void requestStaysPendingUntilOwnerDecision() {
		when(workerRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(advance.getWorker()));
		when(userAccountRepository.findById(2L)).thenReturn(Optional.of(owner));
		when(advanceRepository.findAllByWorker_IdOrderByGrantedDateDesc(1L)).thenReturn(List.of());
		when(advanceRepository.save(any(Advance.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Advance requested = service.request(1L, LocalDate.now(), new BigDecimal("250.00"), "Medical", 2L);

		assertEquals(AdvanceStatus.PENDING, requested.getStatus());
		assertEquals(new BigDecimal("0.00"), requested.getOutstandingBalance());
	}

	@Test
	void requestCannotExceedConfiguredAdvanceLimit() {
		when(workerRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(advance.getWorker()));
		when(userAccountRepository.findById(2L)).thenReturn(Optional.of(owner));
		when(advanceRepository.findAllByWorker_IdOrderByGrantedDateDesc(1L)).thenReturn(List.of());

		assertThrows(IllegalArgumentException.class, () -> service.request(
				1L, LocalDate.now(), new BigDecimal("500.01"), "Medical", 2L));
	}

	@Test
	void approvedAdvanceBecomesEligibleForRecovery() {
		when(advanceRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(advance));
		when(userAccountRepository.findById(2L)).thenReturn(Optional.of(owner));

		Advance decided = service.decide(3L, true, "Approved", 2L);

		assertEquals(AdvanceStatus.APPROVED, decided.getStatus());
		assertEquals(new BigDecimal("250.00"), decided.getOutstandingBalance());
	}
}
