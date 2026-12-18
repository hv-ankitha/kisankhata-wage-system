package com.kisankhata.service;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

	private final PasswordHasher passwordHasher = new PasswordHasher();

	@Test
	void hashesPasswordsWithUniqueSaltsAndVerifiesThem() {
		String firstHash = passwordHasher.hash("FarmWorker!2026");
		String secondHash = passwordHasher.hash("FarmWorker!2026");

		assertNotEquals(firstHash, secondHash);
		assertTrue(passwordHasher.matches("FarmWorker!2026", firstHash));
		assertFalse(passwordHasher.matches("DifferentPass!2026", firstHash));
	}
}
