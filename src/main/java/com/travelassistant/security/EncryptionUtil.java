package com.travelassistant.security;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;


@Component
public class EncryptionUtil {
	@Value("${app.crypto.key}")
	private String key;
	private SecretKeySpec keySpec;

	@PostConstruct
	void init() {
		byte[] raw = new byte[16];
		byte[] src = key.getBytes();
		System.arraycopy(src, 0, raw, 0, Math.min(src.length, 16));
		this.keySpec = new SecretKeySpec(raw, "AES");
	}

	public String encrypt(String plain) {
		if (plain == null) {
			return null;
		}
		try {
			Cipher c = Cipher.getInstance("AES");
			c.init(Cipher.ENCRYPT_MODE, keySpec);
			return Base64.getEncoder().encodeToString(c.doFinal(plain.getBytes()));
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	public String decrypt(String cipher) {
		if (cipher == null) {
			return null;
		}
		try {
			Cipher c = Cipher.getInstance("AES");
			c.init(Cipher.DECRYPT_MODE, keySpec);
			return new String(c.doFinal(Base64.getDecoder().decode(cipher)));
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}
