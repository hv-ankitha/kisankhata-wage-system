package com.kisankhata.dto;
import com.kisankhata.entity.UserRole;


public record AuthUserResponse(Long id, String username, UserRole role, Long workerId) {

	public static AuthUserResponse from(AuthPrincipal principal) {
		return new AuthUserResponse(
				principal.userId(), principal.username(), principal.role(), principal.workerId());
	}
}
