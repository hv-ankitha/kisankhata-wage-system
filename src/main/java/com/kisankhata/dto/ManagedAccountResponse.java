package com.kisankhata.dto;

import com.kisankhata.entity.UserAccount;
import com.kisankhata.entity.UserRole;

public record ManagedAccountResponse(
		Long id,
		String username,
		UserRole role,
		Long workerId,
		boolean active) {

	public static ManagedAccountResponse from(UserAccount account) {
		return new ManagedAccountResponse(
				account.getId(),
				account.getUsername(),
				account.getRole(),
				account.getWorker() == null ? null : account.getWorker().getId(),
				account.isActive());
	}
}
