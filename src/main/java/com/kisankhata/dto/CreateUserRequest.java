package com.kisankhata.dto;
import com.kisankhata.entity.UserRole;


public record CreateUserRequest(String username, String password, UserRole role, Long workerId) {
}
