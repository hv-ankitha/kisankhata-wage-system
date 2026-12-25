package com.kisankhata.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.kisankhata.entity.PayCycle;
import com.kisankhata.entity.PayCycleStatus;
import com.kisankhata.entity.PayCycleType;
import com.kisankhata.entity.UserAccount;
import com.kisankhata.entity.UserRole;
import com.kisankhata.repository.PayCycleRepository;
import com.kisankhata.repository.PayoutRepository;
import com.kisankhata.repository.UserAccountRepository;
import com.kisankhata.repository.WorkLogRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PayCycleServiceTest {

	@Mock
	private PayCycleRepository payCycleRepository;

	@Mock
	private UserAccountRepository userAccountRepository;

	@Mock
	private WorkLogRepository workLogRepository;

	@Mock
	private PayoutRepository payoutRepository;

	private PayCycleService service;
	private UserAccount owner;

	@BeforeEach
	void setUp() {
		service = new PayCycleService(payCycleRepository, userAccountRepository, workLogRepository, payoutRepository);
		owner = new UserAccount("owner", "hash", UserRole.OWNER, null);
	}

	@Test
	void weeklyCycleRequiresExactlySevenDays() {
		assertThrows(IllegalArgumentException.class, () -> service.create(
				"Short week", PayCycleType.WEEKLY, LocalDate.now().minusDays(5),
				LocalDate.now(), 1L));
	}

	@Test
	void cycleCannotCloseWhileUnpaidWorkExists() {
		PayCycle cycle = new PayCycle("Today", PayCycleType.DAILY, LocalDate.now().minusDays(1),
				LocalDate.now().minusDays(1), owner);
		when(payCycleRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(cycle));
		when(workLogRepository.countUnpaidInPeriod(cycle.getPeriodStart(), cycle.getPeriodEnd())).thenReturn(1L);

		assertThrows(IllegalStateException.class, () -> service.close(4L, 1L));
		assertEquals(PayCycleStatus.OPEN, cycle.getStatus());
	}

	@Test
	void cycleClosesWhenAllWorkEntriesHaveBeenSettled() {
		LocalDate yesterday = LocalDate.now().minusDays(1);
		PayCycle cycle = new PayCycle("Yesterday", PayCycleType.DAILY, yesterday, yesterday, owner);
		when(payCycleRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(cycle));
		when(workLogRepository.countUnpaidInPeriod(yesterday, yesterday)).thenReturn(0L);
		when(userAccountRepository.findById(1L)).thenReturn(Optional.of(owner));

		PayCycle closed = service.close(4L, 1L);

		assertEquals(PayCycleStatus.CLOSED, closed.getStatus());
	}
}
