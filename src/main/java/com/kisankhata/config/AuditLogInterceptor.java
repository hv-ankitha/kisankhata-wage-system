package com.kisankhata.config;
import com.kisankhata.dto.AuthPrincipal;
import com.kisankhata.service.AuditLogService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuditLogInterceptor implements HandlerInterceptor {

	private final AuditLogService auditLogService;

	public AuditLogInterceptor(AuditLogService auditLogService) {
		this.auditLogService = auditLogService;
	}

	@Override
	public void afterCompletion(
			HttpServletRequest request,
			HttpServletResponse response,
			Object handler,
			Exception exception) {
		AuthPrincipal actor = (AuthPrincipal) request.getAttribute(AuthWebConfiguration.PRINCIPAL_ATTRIBUTE);
		if (actor == null || !isWriteRequest(request.getMethod()) || response.getStatus() >= 400) {
			return;
		}
		auditLogService.record(
				actor,
				request.getMethod(),
				request.getRequestURI(),
				response.getStatus());
	}

	private boolean isWriteRequest(String method) {
		return HttpMethod.POST.matches(method)
				|| HttpMethod.PUT.matches(method)
				|| HttpMethod.PATCH.matches(method)
				|| HttpMethod.DELETE.matches(method);
	}
}
