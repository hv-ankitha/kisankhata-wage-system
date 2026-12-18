package com.kisankhata.dto;

import java.time.LocalDateTime;

public record AuthSession(String token, LocalDateTime expiresAt, AuthPrincipal user) {
}
