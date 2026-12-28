package com.kisankhata.config;
import com.kisankhata.dto.AuthPrincipal;
import com.kisankhata.entity.UserRole;
import com.kisankhata.exception.AuthException;
import com.kisankhata.service.AuthService;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RoleAuthorizationInterceptorTest {

	private final AuthService authService = org.mockito.Mockito.mock(AuthService.class);
	private final RoleAuthorizationInterceptor interceptor =
			new RoleAuthorizationInterceptor(authService);

	@Test
	void permitsOwnerToCreateFarm() {
		MockHttpServletRequest request = request("POST", "/api/farms", "owner-token");
		when(authService.authenticate("owner-token"))
				.thenReturn(new AuthPrincipal(1L, "owner", UserRole.OWNER, null));

		assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
	}

	@Test
	void rejectsSupervisorFromCreatingFarm() {
		MockHttpServletRequest request = request("POST", "/api/farms", "supervisor-token");
		when(authService.authenticate("supervisor-token"))
				.thenReturn(new AuthPrincipal(2L, "supervisor", UserRole.SUPERVISOR, null));

		assertThrows(
				AuthException.class,
				() -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
	}

	@Test
	void workerCanOnlyReadOwnWorkLogs() {
		MockHttpServletRequest request = request("GET", "/api/work-logs", "worker-token");
		request.setParameter("workerId", "8");
		when(authService.authenticate("worker-token"))
				.thenReturn(new AuthPrincipal(3L, "worker", UserRole.WORKER, 7L));

		assertThrows(
				AuthException.class,
				() -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
	}

	@Test
	void workerCanReadOwnStatementOnly() {
		MockHttpServletRequest request = request("GET", "/api/reports/worker-statement", "worker-token");
		request.setParameter("workerId", "7");
		when(authService.authenticate("worker-token"))
				.thenReturn(new AuthPrincipal(3L, "worker", UserRole.WORKER, 7L));

		assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));

		request.setParameter("workerId", "8");
		assertThrows(
				AuthException.class,
				() -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
	}

	@Test
	void onlyOwnerCanManageNestedUserAccountRoutes() {
		MockHttpServletRequest request = request(
				"PATCH", "/api/auth/users/9/deactivate", "supervisor-token");
		when(authService.authenticate("supervisor-token"))
				.thenReturn(new AuthPrincipal(2L, "supervisor", UserRole.SUPERVISOR, null));

		assertThrows(
				AuthException.class,
				() -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
	}

	@Test
	void onlyOwnerCanUpdateBudgets() {
		MockHttpServletRequest supervisorRequest = request("PUT", "/api/budgets/9", "supervisor-token");
		when(authService.authenticate("supervisor-token"))
				.thenReturn(new AuthPrincipal(2L, "supervisor", UserRole.SUPERVISOR, null));

		assertThrows(
				AuthException.class,
				() -> interceptor.preHandle(supervisorRequest, new MockHttpServletResponse(), new Object()));

		MockHttpServletRequest ownerRequest = request("PUT", "/api/budgets/9", "owner-token");
		when(authService.authenticate("owner-token"))
				.thenReturn(new AuthPrincipal(1L, "owner", UserRole.OWNER, null));

		assertTrue(interceptor.preHandle(ownerRequest, new MockHttpServletResponse(), new Object()));
	}

	@Test
	void rejectsRequestsWithoutBearerToken() {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/workers");

		assertThrows(
				AuthException.class,
				() -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
	}

	@Test
	void requiresBearerTokenForRemovedPasswordResetRoute() {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/password/reset");

		assertThrows(
				AuthException.class,
				() -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
	}

	private MockHttpServletRequest request(String method, String path, String token) {
		MockHttpServletRequest request = new MockHttpServletRequest(method, path);
		request.addHeader("Authorization", "Bearer " + token);
		return request;
	}
}
