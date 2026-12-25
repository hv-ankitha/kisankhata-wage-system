package com.kisankhata.controller;
import com.kisankhata.config.AuthWebConfiguration;
import com.kisankhata.dto.AuthPrincipal;
import com.kisankhata.dto.AuthSessionResponse;
import com.kisankhata.dto.AuthUserResponse;
import com.kisankhata.dto.BootstrapRequest;
import com.kisankhata.dto.BootstrapStatusResponse;
import com.kisankhata.dto.CreateUserRequest;
import com.kisankhata.dto.LoginRequest;
import com.kisankhata.dto.ManagedAccountResponse;
import com.kisankhata.dto.UpdateUserRequest;
import com.kisankhata.entity.UserAccount;
import com.kisankhata.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/bootstrap")
	@ResponseStatus(HttpStatus.CREATED)
	public AuthSessionResponse bootstrap(
			HttpServletRequest httpRequest,
			@RequestHeader("X-Bootstrap-Key") String bootstrapKey,
			@RequestBody BootstrapRequest request) {
		var session = authService.bootstrapOwner(bootstrapKey, request.username(), request.password());
		httpRequest.setAttribute(AuthWebConfiguration.PRINCIPAL_ATTRIBUTE, session.user());
		return AuthSessionResponse.from(session);
	}

	@GetMapping("/bootstrap/status")
	public BootstrapStatusResponse bootstrapStatus() {
		return new BootstrapStatusResponse(authService.isOwnerInitialized());
	}

	@PostMapping("/login")
	public AuthSessionResponse login(HttpServletRequest httpRequest, @RequestBody LoginRequest request) {
		var session = authService.login(request.username(), request.password());
		httpRequest.setAttribute(AuthWebConfiguration.PRINCIPAL_ATTRIBUTE, session.user());
		return AuthSessionResponse.from(session);
	}

	@PostMapping("/users")
	@ResponseStatus(HttpStatus.CREATED)
	public AuthUserResponse createUser(
			HttpServletRequest request,
			@RequestBody CreateUserRequest userRequest) {
		AuthPrincipal actor = (AuthPrincipal) request.getAttribute(AuthWebConfiguration.PRINCIPAL_ATTRIBUTE);
		AuthPrincipal createdUser = authService.createUser(
				actor,
				userRequest.username(),
				userRequest.password(),
				userRequest.role(),
				userRequest.workerId());
		return AuthUserResponse.from(createdUser);
	}

	@GetMapping("/users")
	public List<ManagedAccountResponse> listUsers(HttpServletRequest request) {
		AuthPrincipal actor = (AuthPrincipal) request.getAttribute(AuthWebConfiguration.PRINCIPAL_ATTRIBUTE);
		return authService.listManagedUsers(actor).stream().map(ManagedAccountResponse::from).toList();
	}

	@PutMapping("/users/{userId}")
	public ManagedAccountResponse updateUser(
			HttpServletRequest request,
			@PathVariable Long userId,
			@RequestBody UpdateUserRequest userRequest) {
		AuthPrincipal actor = (AuthPrincipal) request.getAttribute(AuthWebConfiguration.PRINCIPAL_ATTRIBUTE);
		UserAccount account = authService.updateUser(
				actor, userId, userRequest.username(), userRequest.password());
		return ManagedAccountResponse.from(account);
	}

	@PatchMapping("/users/{userId}/deactivate")
	public ManagedAccountResponse deactivateUser(HttpServletRequest request, @PathVariable Long userId) {
		AuthPrincipal actor = (AuthPrincipal) request.getAttribute(AuthWebConfiguration.PRINCIPAL_ATTRIBUTE);
		return ManagedAccountResponse.from(authService.deactivateUser(actor, userId));
	}

	@GetMapping("/me")
	public AuthUserResponse currentUser(HttpServletRequest request) {
		AuthPrincipal principal = (AuthPrincipal) request.getAttribute(AuthWebConfiguration.PRINCIPAL_ATTRIBUTE);
		return AuthUserResponse.from(principal);
	}

	@PostMapping("/logout")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void logout(HttpServletRequest request) {
		String token = (String) request.getAttribute(AuthWebConfiguration.TOKEN_ATTRIBUTE);
		authService.logout(token);
	}
}
