package com.kisankhata.config;
import com.kisankhata.dto.AuthPrincipal;
import com.kisankhata.entity.UserRole;
import com.kisankhata.entity.Worker;
import com.kisankhata.exception.AuthException;
import com.kisankhata.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RoleAuthorizationInterceptor implements HandlerInterceptor {

	private final AuthService authService;

	public RoleAuthorizationInterceptor(AuthService authService) {
		this.authService = authService;
	}

	@Override
	public boolean preHandle(
			HttpServletRequest request,
			HttpServletResponse response,
			Object handler) {
		String path = request.getRequestURI();
		String method = request.getMethod();
		if (isPublic(path, method)) {
			return true;
		}

		AuthPrincipal principal = authService.authenticate(bearerToken(request));
		request.setAttribute(AuthWebConfiguration.PRINCIPAL_ATTRIBUTE, principal);
		request.setAttribute(AuthWebConfiguration.TOKEN_ATTRIBUTE, bearerToken(request));
		authorize(principal, request, path, method);
		return true;
	}

	private boolean isPublic(String path, String method) {
		return path.equals("/api/health")
				|| (path.equals("/api/auth/login") && HttpMethod.POST.matches(method))
				|| (path.equals("/api/auth/bootstrap") && HttpMethod.POST.matches(method))
				|| (path.equals("/api/auth/bootstrap/status") && HttpMethod.GET.matches(method));
	}

	private String bearerToken(HttpServletRequest request) {
		String authorization = request.getHeader("Authorization");
		if (authorization == null || !authorization.startsWith("Bearer ")) {
			throw new AuthException(401, "A bearer token is required");
		}
		String token = authorization.substring("Bearer ".length()).trim();
		if (token.isEmpty()) {
			throw new AuthException(401, "A bearer token is required");
		}
		return token;
	}

	private void authorize(AuthPrincipal principal, HttpServletRequest request, String path, String method) {
		if (path.equals("/api/auth/me") || path.equals("/api/auth/logout")) {
			return;
		}
		if (path.equals("/api/auth/users") || path.startsWith("/api/auth/users/")) {
			requireRole(principal, UserRole.OWNER);
			return;
		}
		if (path.startsWith("/api/pay-cycles")) {
			if (HttpMethod.GET.matches(method)) {
				requireManagementRole(principal);
			} else {
				requireRole(principal, UserRole.OWNER);
			}
			return;
		}
		if (path.equals("/api/wage-rules")) {
			if (HttpMethod.GET.matches(method)) {
				requireManagementRole(principal);
			} else {
				requireRole(principal, UserRole.OWNER);
			}
			return;
		}
		if (path.matches("/api/advances/\\d+/decision")) {
			requireRole(principal, UserRole.OWNER);
			return;
		}
		if (path.equals("/api/advances")) {
			if (principal.role() == UserRole.WORKER) {
				if (HttpMethod.GET.matches(method)) {
					requireOwnWorker(request, principal);
				} else if (!HttpMethod.POST.matches(method)) {
					throw forbidden();
				}
			} else {
				requireManagementRole(principal);
			}
			return;
		}
		if (path.equals("/api/payouts")) {
			if (HttpMethod.GET.matches(method)) {
				if (principal.role() == UserRole.WORKER) {
					requireOwnWorker(request, principal);
				} else {
					requireManagementRole(principal);
				}
			} else {
				requireRole(principal, UserRole.OWNER);
			}
			return;
		}
		if (path.startsWith("/api/payouts/cycles/")) {
			requireRole(principal, UserRole.OWNER);
			return;
		}
		if (path.equals("/api/audit-logs")) {
			requireRole(principal, UserRole.OWNER);
			return;
		}
		if (path.equals("/api/farms") || path.startsWith("/api/farms/")
				|| path.equals("/api/fields") || path.startsWith("/api/fields/")
				|| path.equals("/api/jobs") || path.startsWith("/api/jobs/")
				|| path.equals("/api/workers") || path.startsWith("/api/workers/")) {
			if (HttpMethod.GET.matches(method)) {
				requireManagementRole(principal);
			} else {
				requireRole(principal, UserRole.OWNER);
			}
			return;
		}
		if (path.equals("/api/work-logs")
				|| path.equals("/api/notifications")
				|| path.startsWith("/api/notifications/")) {
			if (principal.role() == UserRole.WORKER) {
				if (!HttpMethod.GET.matches(method)
						&& !path.startsWith("/api/notifications/")) {
					throw forbidden();
				}
				if (path.startsWith("/api/notifications/")
						&& !HttpMethod.PATCH.matches(method)) {
					throw forbidden();
				}
				requireOwnWorker(request, principal);
			} else {
				requireManagementRole(principal);
			}
			return;
		}
		if (path.equals("/api/budgets")) {
			if (HttpMethod.POST.matches(method)) {
				requireRole(principal, UserRole.OWNER);
			} else if (HttpMethod.GET.matches(method)) {
				requireManagementRole(principal);
			} else {
				throw forbidden();
			}
			return;
		}
		if (path.matches("/api/budgets/\\d+")) {
			if (!HttpMethod.PUT.matches(method)) {
				throw forbidden();
			}
			requireRole(principal, UserRole.OWNER);
			return;
		}
		if (path.equals("/api/reports/worker-statement")) {
			if (principal.role() == UserRole.WORKER) {
				if (!HttpMethod.GET.matches(method)) {
					throw forbidden();
				}
				requireOwnWorker(request, principal);
			} else {
				requireManagementRole(principal);
			}
			return;
		}
		if (path.startsWith("/api/reports/")) {
			requireManagementRole(principal);
			return;
		}

		requireManagementRole(principal);
	}

	private void requireOwnWorker(HttpServletRequest request, AuthPrincipal principal) {
		String requestedWorkerId = request.getParameter("workerId");
		if (principal.workerId() == null
				|| requestedWorkerId == null
				|| !requestedWorkerId.equals(principal.workerId().toString())) {
			throw forbidden();
		}
	}

	private void requireManagementRole(AuthPrincipal principal) {
		if (principal.role() != UserRole.OWNER && principal.role() != UserRole.SUPERVISOR) {
			throw forbidden();
		}
	}

	private void requireRole(AuthPrincipal principal, UserRole requiredRole) {
		if (principal.role() != requiredRole) {
			throw forbidden();
		}
	}

	private AuthException forbidden() {
		return new AuthException(403, "You do not have permission to access this resource");
	}
}
