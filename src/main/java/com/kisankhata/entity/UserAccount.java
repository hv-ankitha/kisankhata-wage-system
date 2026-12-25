package com.kisankhata.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_accounts")
public class UserAccount {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 60)
	private String username;

	@Column(name = "password_hash", nullable = false, length = 200)
	private String passwordHash;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private UserRole role;

	@Column(name = "owner_slot", unique = true, length = 20)
	private String ownerSlot;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "worker_id", unique = true)
	private Worker worker;

	@Column(nullable = false)
	private boolean active;

	protected UserAccount() {
	}

	public UserAccount(String username, String passwordHash, UserRole role, Worker worker) {
		this.username = username;
		this.passwordHash = passwordHash;
		this.role = role;
		this.ownerSlot = role == UserRole.OWNER ? "OWNER" : null;
		this.worker = worker;
		this.active = true;
	}

	public Long getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public UserRole getRole() {
		return role;
	}

	public Worker getWorker() {
		return worker;
	}

	public boolean isActive() {
		return active;
	}

	public void deactivate() {
		this.active = false;
	}

	public void updateCredentials(String username, String passwordHash) {
		this.username = username;
		this.passwordHash = passwordHash;
	}
}
