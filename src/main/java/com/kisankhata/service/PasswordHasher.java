package com.kisankhata.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.stereotype.Component;

@Component
public class PasswordHasher {

	private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
	private static final int ITERATIONS = 310_000;
	private static final int SALT_LENGTH = 16;
	private static final int HASH_LENGTH = 256;
	private final SecureRandom secureRandom = new SecureRandom();

	public String hash(String password) {
		byte[] salt = new byte[SALT_LENGTH];
		secureRandom.nextBytes(salt);
		byte[] passwordHash = derive(password.toCharArray(), salt, ITERATIONS);
		return ALGORITHM + "$" + ITERATIONS + "$"
				+ Base64.getEncoder().encodeToString(salt) + "$"
				+ Base64.getEncoder().encodeToString(passwordHash);
	}

	public boolean matches(String password, String encodedPassword) {
		String[] parts = encodedPassword.split("\\$", -1);
		if (parts.length != 4 || !ALGORITHM.equals(parts[0])) {
			return false;
		}

		try {
			int iterations = Integer.parseInt(parts[1]);
			byte[] salt = Base64.getDecoder().decode(parts[2]);
			byte[] expectedHash = Base64.getDecoder().decode(parts[3]);
			if (iterations < 1
					|| salt.length != SALT_LENGTH
					|| expectedHash.length != HASH_LENGTH / Byte.SIZE) {
				return false;
			}
			return MessageDigest.isEqual(expectedHash, derive(password.toCharArray(), salt, iterations));
		} catch (IllegalArgumentException exception) {
			return false;
		}
	}

	private byte[] derive(char[] password, byte[] salt, int iterations) {
		PBEKeySpec specification = new PBEKeySpec(password, salt, iterations, HASH_LENGTH);
		try {
			return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(specification).getEncoded();
		} catch (GeneralSecurityException exception) {
			throw new IllegalStateException("Password hashing is unavailable", exception);
		} finally {
			specification.clearPassword();
			java.util.Arrays.fill(password, '\0');
		}
	}
}
