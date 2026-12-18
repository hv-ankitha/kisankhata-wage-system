package com.kisankhata.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AuthWebConfiguration implements WebMvcConfigurer {

	public static final String PRINCIPAL_ATTRIBUTE = AuthWebConfiguration.class.getName() + ".principal";
	public static final String TOKEN_ATTRIBUTE = AuthWebConfiguration.class.getName() + ".token";

	private final RoleAuthorizationInterceptor authorizationInterceptor;
	private final AuditLogInterceptor auditLogInterceptor;

	public AuthWebConfiguration(
			RoleAuthorizationInterceptor authorizationInterceptor,
			AuditLogInterceptor auditLogInterceptor) {
		this.authorizationInterceptor = authorizationInterceptor;
		this.auditLogInterceptor = auditLogInterceptor;
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(authorizationInterceptor).addPathPatterns("/api/**");
		registry.addInterceptor(auditLogInterceptor).addPathPatterns("/api/**");
	}
}
