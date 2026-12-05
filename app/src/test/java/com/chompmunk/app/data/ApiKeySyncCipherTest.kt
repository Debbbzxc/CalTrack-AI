package com.chompmunk.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiKeySyncCipherTest {

    @Test
    fun encryptAndDecryptRoundTripWithPassphrase() {
        val apiKey = "AIzaSyTestKey1234567890"
        val passphrase = "my-strong-sync-passphrase"

        val envelope = ApiKeySyncCipher.encrypt(
            apiKey = "  $apiKey  ",
            passphrase = passphrase,
            updatedAtMillis = 1_700_000_000_000L,
            iterations = ApiKeySyncCipher.MIN_ITERATIONS
        )

        assertFalse(envelope.ciphertext.contains(apiKey))
        val map = ApiKeySyncCipher.toMap(envelope)
        val parsed = ApiKeySyncCipher.fromMap(map)
        assertNotNull(parsed)

        val decrypted = ApiKeySyncCipher.decrypt(parsed!!, passphrase)
        assertTrue(decrypted.isSuccess)
        assertEquals(apiKey, decrypted.getOrNull())
    }

    @Test
    fun decryptFailsWithWrongPassphrase() {
        val envelope = ApiKeySyncCipher.encrypt(
            apiKey = "AIzaSySecretKey",
            passphrase = "correct-passphrase",
            iterations = ApiKeySyncCipher.MIN_ITERATIONS
        )

        val result = ApiKeySyncCipher.decrypt(envelope, "wrong-passphrase")
        assertTrue(result.isFailure)
    }

    @Test
    fun encryptGeneratesFreshSaltAndIvEachTime() {
        val a = ApiKeySyncCipher.encrypt("AIzaSySameKey", "same-passphrase", iterations = ApiKeySyncCipher.MIN_ITERATIONS)
        val b = ApiKeySyncCipher.encrypt("AIzaSySameKey", "same-passphrase", iterations = ApiKeySyncCipher.MIN_ITERATIONS)

        assertNotEquals(a.salt, b.salt)
        assertNotEquals(a.iv, b.iv)
        assertNotEquals(a.ciphertext, b.ciphertext)
    }

    @Test(expected = IllegalArgumentException::class)
    fun encryptRejectsShortPassphrase() {
        ApiKeySyncCipher.encrypt("AIzaSySecretKey", "12345", iterations = ApiKeySyncCipher.MIN_ITERATIONS)
    }

    @Test
    fun fromMapRejectsTamperedOrIncompletePayload() {
        assertNull(ApiKeySyncCipher.fromMap(emptyMap()))
        assertNull(
            ApiKeySyncCipher.fromMap(
                mapOf(
                    "version" to 2,
                    "kdf" to ApiKeySyncCipher.KDF,
                    "iterations" to ApiKeySyncCipher.MIN_ITERATIONS,
                    "salt" to "abc",
                    "iv" to "def",
                    "ciphertext" to "ghi",
                    "updatedAtMillis" to 123L
                )
            )
        )
    }
}
