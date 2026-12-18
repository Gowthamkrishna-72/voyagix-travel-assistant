package com.travelassistant.security;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class EncryptionUtilTest {

	@Test
	void encryptAndDecryptRoundTripUsesRandomIv() {
		EncryptionUtil util = new EncryptionUtil();
		ReflectionTestUtils.setField(util, "key", "test-only-encryption-key-32-chars-long");
		util.init();

		String plain = "9876543210";
		String enc1 = util.encrypt(plain);
		String enc2 = util.encrypt(plain);

		assertNotNull(enc1);
		assertTrue(enc1.startsWith("v2:"));
		assertNotEquals(enc1, enc2, "AES-GCM must use a random IV per encryption");
		assertEquals(plain, util.decrypt(enc1));
		assertEquals(plain, util.decrypt(enc2));
	}

	@Test
	void nullAndShortKeyValidation() {
		EncryptionUtil util = new EncryptionUtil();
		ReflectionTestUtils.setField(util, "key", "short");
		assertThrows(IllegalStateException.class, util::init);

		ReflectionTestUtils.setField(util, "key", "valid-16-char-key");
		util.init();
		assertNull(util.encrypt(null));
		assertNull(util.decrypt(null));
	}
}
