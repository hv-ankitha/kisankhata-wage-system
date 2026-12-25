package com.kisankhata.dto;

import java.time.LocalDateTime;

public record AuthSessionResponse(String token, LocalDateTime expiresAt, AuthUserResponse user) {

	public static AuthSessionResponse from(AuthSession session) {
		return new AuthSessionResponse(
				session.token(),
				session.expiresAt(),
				AuthUserResponse.from(session.user()));
	}
}
