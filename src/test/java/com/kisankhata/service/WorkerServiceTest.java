package com.kisankhata.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.kisankhata.entity.PayType;
import com.kisankhata.entity.Worker;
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
class WorkerServiceTest {

	@Mock
	private WorkerRepository workerRepository;

	@Mock
	private UserAccountRepository userAccountRepository;

	private WorkerService workerService;

	@BeforeEach
	void setUp() {
		workerService = new WorkerService(workerRepository, userAccountRepository);
	}

	@Test
	void acceptsTenDigitPhoneOnRegistration() {
		when(workerRepository.save(any(Worker.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Worker worker = workerService.register(
				"Asha", "9876543210", null, LocalDate.now(), PayType.DAILY, BigDecimal.ZERO, null);

		assertEquals("9876543210", worker.getPhone());
	}

	@Test
	void rejectsPhoneNumbersThatAreNotExactlyTenDigitsOnRegistration() {
		for (String phone : List.of("123456789", "12345678901", "12345abcde")) {
			assertThrows(IllegalArgumentException.class, () -> workerService.register(
					"Asha", phone, null, LocalDate.now(), PayType.DAILY, BigDecimal.ZERO, null));
		}
	}

	@Test
	void rejectsPhoneNumbersThatAreNotExactlyTenDigitsOnUpdate() {
		Worker worker = new Worker(
				"Asha", "9876543210", null, LocalDate.now(), PayType.DAILY, BigDecimal.ZERO, null);
		when(workerRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(worker));

		assertThrows(IllegalArgumentException.class, () -> workerService.update(
				1L, "Asha", "12345abcde", null, LocalDate.now(), PayType.DAILY, BigDecimal.ZERO, null));
	}
}
