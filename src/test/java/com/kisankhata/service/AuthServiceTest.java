package com.kisankhata.service;
import com.kisankhata.dto.AuthSession;
import com.kisankhata.entity.LoginSession;
import com.kisankhata.entity.UserAccount;
import com.kisankhata.entity.UserRole;
import com.kisankhata.exception.AuthException;
import com.kisankhata.repository.LoginSessionRepository;
import com.kisankhata.repository.UserAccountRepository;
import com.kisankhata.repository.WorkerRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

	@Mock
	private UserAccountRepository userAccountRepository;

	@Mock
	private LoginSessionRepository loginSessionRepository;

	@Mock
	private WorkerRepository workerRepository;

	@Mock
	private PasswordHasher passwordHasher;

	private AuthService authService;

	@BeforeEach
	void setUp() {
		authService = new AuthService(
				userAccountRepository,
				loginSessionRepository,
				workerRepository,
				passwordHasher,
				"bootstrap-secret");
	}

	@Test
	void loginCreatesExpiringSessionForValidCredentials() {
		UserAccount account = new UserAccount(
				"owner", "hashed-password", UserRole.OWNER, null);
		when(userAccountRepository.findByUsername("owner")).thenReturn(Optional.of(account));
		when(passwordHasher.matches("CorrectHorseBattery!", "hashed-password")).thenReturn(true);
		when(loginSessionRepository.save(any(LoginSession.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		AuthSession session = authService.login(" OWNER ", "CorrectHorseBattery!");

		assertEquals("owner", session.user().username());
		assertEquals(UserRole.OWNER, session.user().role());
		assertEquals(43, session.token().length());
		verify(loginSessionRepository).save(any(LoginSession.class));
	}

	@Test
	void loginRejectsIncorrectPassword() {
		UserAccount account = new UserAccount(
				"owner", "hashed-password", UserRole.OWNER, null);
		when(userAccountRepository.findByUsername("owner")).thenReturn(Optional.of(account));
		when(passwordHasher.matches("IncorrectPassword!", "hashed-password")).thenReturn(false);

		assertThrows(
				AuthException.class,
				() -> authService.login("owner", "IncorrectPassword!"));
	}

	@Test
	void loginRejectsMissingCredentialsAsUnauthorized() {
		assertThrows(AuthException.class, () -> authService.login(null, null));
	}
}
