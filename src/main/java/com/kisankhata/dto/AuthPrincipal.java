package com.kisankhata.dto;
import com.kisankhata.entity.UserRole;


public record AuthPrincipal(Long userId, String username, UserRole role, Long workerId) {
}
