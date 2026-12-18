package com.travelassistant.security;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Authenticated AES-256-GCM encryption utility for sensitive PII fields.
 * Supports decrypting legacy AES-ECB values while encrypting all new values with AES-256-GCM.
 */
@Component
public class EncryptionUtil {
	private static final String GCM_PREFIX = "v2:";
	private static final int GCM_IV_LENGTH = 12;
	private static final int GCM_TAG_BITS = 128;

	@Value("${app.crypto.key:}")
	private String key;

	private SecretKeySpec gcmKeySpec;
	private SecretKeySpec legacyKeySpec;
	private final SecureRandom secureRandom = new SecureRandom();

	@PostConstruct
	void init() {
		if (key == null || key.isBlank() || key.length() < 16) {
			throw new IllegalStateException(
					"app.crypto.key (APP_CRYPTO_KEY) must be configured with at least 16 characters.");
		}
		try {
			MessageDigest sha = MessageDigest.getInstance("SHA-256");
			byte[] derived = sha.digest(key.getBytes(StandardCharsets.UTF_8));
			this.gcmKeySpec = new SecretKeySpec(derived, "AES");

			byte[] legacyRaw = new byte[16];
			byte[] src = key.getBytes(StandardCharsets.UTF_8);
			System.arraycopy(src, 0, legacyRaw, 0, Math.min(src.length, 16));
			this.legacyKeySpec = new SecretKeySpec(legacyRaw, "AES");
		} catch (Exception e) {
			throw new IllegalStateException("Failed to initialize EncryptionUtil", e);
		}
	}

	public String encrypt(String plain) {
		if (plain == null) {
			return null;
		}
		try {
			byte[] iv = new byte[GCM_IV_LENGTH];
			secureRandom.nextBytes(iv);
			Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
			cipher.init(Cipher.ENCRYPT_MODE, gcmKeySpec, new GCMParameterSpec(GCM_TAG_BITS, iv));
			byte[] encrypted = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
			byte[] combined = ByteBuffer.allocate(iv.length + encrypted.length).put(iv).put(encrypted).array();
			return GCM_PREFIX + Base64.getEncoder().encodeToString(combined);
		} catch (Exception e) {
			throw new IllegalStateException("Encryption failed", e);
		}
	}

	public String decrypt(String cipherText) {
		if (cipherText == null || cipherText.isBlank()) {
			return cipherText;
		}
		try {
			if (cipherText.startsWith(GCM_PREFIX)) {
				byte[] combined = Base64.getDecoder().decode(cipherText.substring(GCM_PREFIX.length()));
				if (combined.length <= GCM_IV_LENGTH) {
					throw new IllegalArgumentException("Malformed ciphertext");
				}
				ByteBuffer buffer = ByteBuffer.wrap(combined);
				byte[] iv = new byte[GCM_IV_LENGTH];
				buffer.get(iv);
				byte[] encrypted = new byte[buffer.remaining()];
				buffer.get(encrypted);

				Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
				cipher.init(Cipher.DECRYPT_MODE, gcmKeySpec, new GCMParameterSpec(GCM_TAG_BITS, iv));
				return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
			}

			// Legacy AES-ECB fallback for previously stored records
			Cipher legacy = Cipher.getInstance("AES/ECB/PKCS5Padding");
			legacy.init(Cipher.DECRYPT_MODE, legacyKeySpec);
			return new String(legacy.doFinal(Base64.getDecoder().decode(cipherText)), StandardCharsets.UTF_8);
		} catch (Exception e) {
			throw new IllegalStateException("Decryption failed", e);
		}
	}
}
