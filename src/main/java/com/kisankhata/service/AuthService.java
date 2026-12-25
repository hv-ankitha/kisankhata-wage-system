package com.kisankhata.service;
import com.kisankhata.dto.AuthPrincipal;
import com.kisankhata.dto.AuthSession;
import com.kisankhata.entity.LoginSession;
import com.kisankhata.entity.UserAccount;
import com.kisankhata.entity.UserRole;
import com.kisankhata.entity.Worker;
import com.kisankhata.exception.AuthException;
import com.kisankhata.repository.LoginSessionRepository;
import com.kisankhata.repository.UserAccountRepository;
import com.kisankhata.repository.WorkerRepository;

import jakarta.persistence.EntityNotFoundException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.List;
import java.util.Objects;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

@Service
public class AuthService {

	private static final int TOKEN_BYTES = 32;
	private static final int SESSION_HOURS = 12;

	private final UserAccountRepository userAccountRepository;
	private final LoginSessionRepository loginSessionRepository;
	private final WorkerRepository workerRepository;
	private final PasswordHasher passwordHasher;
	private final String bootstrapKey;
	private final SecureRandom secureRandom = new SecureRandom();

	public AuthService(
			UserAccountRepository userAccountRepository,
			LoginSessionRepository loginSessionRepository,
			WorkerRepository workerRepository,
			PasswordHasher passwordHasher,
			@Value("${KISANKHATA_BOOTSTRAP_KEY:}") String bootstrapKey) {
		this.userAccountRepository = userAccountRepository;
		this.loginSessionRepository = loginSessionRepository;
		this.workerRepository = workerRepository;
		this.passwordHasher = passwordHasher;
		this.bootstrapKey = bootstrapKey;
	}

	@Transactional
	public AuthSession bootstrapOwner(String suppliedKey, String username, String password) {
		if (bootstrapKey.isBlank()) {
			throw new AuthException(503, "Owner bootstrap is disabled; configure KISANKHATA_BOOTSTRAP_KEY");
		}
		if (!constantTimeEquals(bootstrapKey, suppliedKey)) {
			throw new AuthException(401, "Invalid bootstrap key");
		}
		if (userAccountRepository.count() != 0) {
			throw new AuthException(409, "Owner account has already been initialized");
		}
		UserAccount account = createAccount(username, password, UserRole.OWNER, null);
		return createSession(account);
	}

	@Transactional(readOnly = true)
	public boolean isOwnerInitialized() {
		return userAccountRepository.count() != 0;
	}

	@Transactional
	public AuthSession login(String username, String password) {
		if (username == null || username.isBlank() || password == null) {
			throw new AuthException(401, "Invalid username or password");
		}
		String trimmedUsername = username.trim();
		if (trimmedUsername.length() < 3 || trimmedUsername.length() > 60) {
			throw new AuthException(401, "Invalid username or password");
		}
		String normalizedUsername = trimmedUsername.toLowerCase(Locale.ROOT);
		UserAccount account = userAccountRepository.findByUsername(normalizedUsername)
				.orElseThrow(() -> new AuthException(401, "Invalid username or password"));
		if (!account.isActive() || !passwordHasher.matches(password, account.getPasswordHash())) {
			throw new AuthException(401, "Invalid username or password");
		}
		return createSession(account);
	}

	@Transactional
	public AuthPrincipal createUser(
			AuthPrincipal actor,
			String username,
			String password,
			UserRole role,
			Long workerId) {
		if (actor == null || actor.role() != UserRole.OWNER) {
			throw new AuthException(403, "Only an owner can create user accounts");
		}
		if (role == null || role == UserRole.OWNER) {
			throw new IllegalArgumentException("Only SUPERVISOR or WORKER accounts can be created here");
		}

		Worker worker = null;
		if (role == UserRole.WORKER) {
			if (workerId == null || workerId <= 0) {
				throw new IllegalArgumentException("workerId is required for a worker account");
			}
			worker = workerRepository.findById(workerId)
					.orElseThrow(() -> new EntityNotFoundException("Worker not found: " + workerId));
			if (!worker.isActive()) {
				throw new IllegalArgumentException("Cannot create an account for an inactive worker");
			}
		} else if (workerId != null) {
			throw new IllegalArgumentException("workerId is only valid for a WORKER account");
		}

		UserAccount account = createAccount(username, password, role, worker);
		return principal(account);
	}

	@Transactional(readOnly = true)
	public List<UserAccount> listManagedUsers(AuthPrincipal actor) {
		requireOwner(actor);
		return userAccountRepository.findAll().stream()
				.filter(account -> account.getRole() != UserRole.OWNER)
				.toList();
	}

	@Transactional
	public UserAccount updateUser(
			AuthPrincipal actor,
			Long userId,
			String username,
			String password) {
		requireOwner(actor);
		UserAccount account = userAccountRepository.findById(userId)
				.orElseThrow(() -> new EntityNotFoundException("User account not found: " + userId));
		if (account.getRole() == UserRole.OWNER) {
			throw new IllegalArgumentException("The owner account cannot be changed from team management");
		}
		String normalizedUsername = normalizeUsername(username);
		validatePassword(password);
		if (userAccountRepository.existsByUsernameAndIdNot(normalizedUsername, userId)) {
			throw new AuthException(409, "Username is already in use");
		}
		account.updateCredentials(normalizedUsername, passwordHasher.hash(password));
		return account;
	}

	@Transactional
	public UserAccount deactivateUser(AuthPrincipal actor, Long userId) {
		requireOwner(actor);
		UserAccount account = userAccountRepository.findById(userId)
				.orElseThrow(() -> new EntityNotFoundException("User account not found: " + userId));
		if (account.getRole() == UserRole.OWNER || Objects.equals(account.getId(), actor.userId())) {
			throw new IllegalArgumentException("The owner account cannot be deactivated");
		}
		if (account.getWorker() != null) {
			account.getWorker().deactivate();
		}
		account.deactivate();
		return account;
	}

	private void requireOwner(AuthPrincipal actor) {
		if (actor == null || actor.role() != UserRole.OWNER) {
			throw new AuthException(403, "Only an owner can manage user accounts");
		}
	}

	@Transactional(readOnly = true)
	public AuthPrincipal authenticate(String token) {
		if (token == null || !token.matches("[A-Za-z0-9_-]{43}")) {
			throw new AuthException(401, "Authentication is required");
		}
		LoginSession session = loginSessionRepository
				.findByTokenHashAndExpiresAtAfter(hashToken(token), LocalDateTime.now())
				.orElseThrow(() -> new AuthException(401, "Invalid or expired session"));
		if (!session.getUser().isActive()) {
			throw new AuthException(401, "User account is inactive");
		}
		return principal(session.getUser());
	}

	@Transactional
	public void logout(String token) {
		if (token != null && !token.isBlank()) {
			loginSessionRepository.deleteByTokenHash(hashToken(token));
		}
	}

	private UserAccount createAccount(
			String username,
			String password,
			UserRole role,
			Worker worker) {
		String normalizedUsername = normalizeUsername(username);
		validatePassword(password);
		if (userAccountRepository.findByUsername(normalizedUsername).isPresent()) {
			throw new AuthException(409, "Username is already in use");
		}
		try {
			return userAccountRepository.save(new UserAccount(
					normalizedUsername, passwordHasher.hash(password), role, worker));
		} catch (DataIntegrityViolationException exception) {
			throw new AuthException(409, "Username or worker account is already in use");
		}
	}

	private AuthSession createSession(UserAccount account) {
		byte[] tokenBytes = new byte[TOKEN_BYTES];
		secureRandom.nextBytes(tokenBytes);
		String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
		LocalDateTime expiresAt = LocalDateTime.now().plusHours(SESSION_HOURS);
		loginSessionRepository.save(new LoginSession(account, hashToken(token), expiresAt));
		return new AuthSession(token, expiresAt, principal(account));
	}

	private AuthPrincipal principal(UserAccount account) {
		Long workerId = account.getWorker() == null ? null : account.getWorker().getId();
		return new AuthPrincipal(account.getId(), account.getUsername(), account.getRole(), workerId);
	}

	private String normalizeUsername(String username) {
		if (username == null || username.isBlank()) {
			throw new IllegalArgumentException("username is required");
		}
		String normalized = username.trim().toLowerCase(Locale.ROOT);
		if (normalized.length() < 3 || normalized.length() > 60) {
			throw new IllegalArgumentException("username must be between 3 and 60 characters");
		}
		return normalized;
	}

	private void validatePassword(String password) {
		if (password == null || password.length() < 12 || password.length() > 128) {
			throw new IllegalArgumentException("password must be between 12 and 128 characters");
		}
	}

	private String hashToken(String token) {
		try {
			byte[] digest = MessageDigest.getInstance("SHA-256")
					.digest(token.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("Token hashing is unavailable", exception);
		}
	}

	private boolean constantTimeEquals(String expected, String provided) {
		if (provided == null) {
			return false;
		}
		return MessageDigest.isEqual(
				expected.getBytes(StandardCharsets.UTF_8),
				provided.getBytes(StandardCharsets.UTF_8));
	}
}
