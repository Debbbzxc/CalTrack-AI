package com.chompmunk.app.data

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class EncryptedApiKeyEnvelope(
    val version: Int = ApiKeySyncCipher.VERSION,
    val kdf: String = ApiKeySyncCipher.KDF,
    val iterations: Int = ApiKeySyncCipher.DEFAULT_ITERATIONS,
    val salt: String,
    val iv: String,
    val ciphertext: String,
    val updatedAtMillis: Long
)

/**
 * Zero-knowledge client-side encryption for syncing a user's Gemini API key via Firestore.
 * Uses PBKDF2-HMAC-SHA256 + AES-256-GCM with a random salt and IV per upload so neither
 * Firestore admins nor Firestore's local SQLite cache can read the plaintext key.
 */
object ApiKeySyncCipher {
    const val VERSION = 1
    const val KDF = "PBKDF2WithHmacSHA256"
    const val DEFAULT_ITERATIONS = 210_000
    const val MIN_ITERATIONS = 100_000
    const val MAX_ITERATIONS = 1_000_000
    const val MIN_PASSPHRASE_LENGTH = 6

    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val GCM_TAG_BITS = 128
    private val AAD = "chompmunk:gemini-api-key:v1".toByteArray(Charsets.UTF_8)
    private val secureRandom = SecureRandom()

    fun encrypt(
        apiKey: String,
        passphrase: String,
        updatedAtMillis: Long = System.currentTimeMillis(),
        iterations: Int = DEFAULT_ITERATIONS
    ): EncryptedApiKeyEnvelope {
        val cleanKey = apiKey.trim()
        require(cleanKey.isNotEmpty()) { "Enter a Gemini API key first." }
        require(passphrase.length >= MIN_PASSPHRASE_LENGTH) {
            "Sync passphrase must be at least $MIN_PASSPHRASE_LENGTH characters."
        }
        require(iterations in MIN_ITERATIONS..MAX_ITERATIONS) {
            "Invalid KDF iteration count."
        }

        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val iv = ByteArray(IV_BYTES).also { secureRandom.nextBytes(it) }
        val keyBytes = deriveKey(passphrase, salt, iterations)
        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.updateAAD(AAD)
            val encrypted = cipher.doFinal(cleanKey.toByteArray(Charsets.UTF_8))
            val encoder = Base64.getEncoder()
            return EncryptedApiKeyEnvelope(
                version = VERSION,
                kdf = KDF,
                iterations = iterations,
                salt = encoder.encodeToString(salt),
                iv = encoder.encodeToString(iv),
                ciphertext = encoder.encodeToString(encrypted),
                updatedAtMillis = updatedAtMillis
            )
        } finally {
            keyBytes.fill(0)
        }
    }

    fun decrypt(envelope: EncryptedApiKeyEnvelope, passphrase: String): Result<String> {
        if (passphrase.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your sync passphrase."))
        }
        if (envelope.version != VERSION || envelope.kdf != KDF) {
            return Result.failure(IllegalArgumentException("Unsupported encrypted key format."))
        }
        if (envelope.iterations !in MIN_ITERATIONS..MAX_ITERATIONS) {
            return Result.failure(IllegalArgumentException("Invalid key derivation parameters."))
        }

        return runCatching {
            val decoder = Base64.getDecoder()
            val salt = decoder.decode(envelope.salt)
            val iv = decoder.decode(envelope.iv)
            val ciphertext = decoder.decode(envelope.ciphertext)
            require(salt.size == SALT_BYTES && iv.size == IV_BYTES && ciphertext.isNotEmpty()) {
                "Corrupted cloud key data."
            }
            val keyBytes = deriveKey(passphrase, salt, envelope.iterations)
            try {
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
                cipher.updateAAD(AAD)
                val plain = String(cipher.doFinal(ciphertext), Charsets.UTF_8).trim()
                require(plain.isNotEmpty()) { "Decrypted key is empty." }
                plain
            } finally {
                keyBytes.fill(0)
            }
        }.recoverCatching {
            throw IllegalArgumentException("Incorrect sync passphrase or corrupted cloud key.")
        }
    }

    fun toMap(envelope: EncryptedApiKeyEnvelope): Map<String, Any> = mapOf(
        "version" to envelope.version,
        "kdf" to envelope.kdf,
        "iterations" to envelope.iterations,
        "salt" to envelope.salt,
        "iv" to envelope.iv,
        "ciphertext" to envelope.ciphertext,
        "updatedAtMillis" to envelope.updatedAtMillis
    )

    fun fromMap(map: Map<String, Any?>): EncryptedApiKeyEnvelope? {
        val version = (map["version"] as? Number)?.toInt() ?: return null
        val kdf = (map["kdf"] as? String)?.takeIf { it.isNotBlank() } ?: return null
        val iterations = (map["iterations"] as? Number)?.toInt() ?: return null
        val salt = (map["salt"] as? String)?.takeIf { it.isNotBlank() } ?: return null
        val iv = (map["iv"] as? String)?.takeIf { it.isNotBlank() } ?: return null
        val ciphertext = (map["ciphertext"] as? String)?.takeIf { it.isNotBlank() } ?: return null
        val updatedAtMillis = (map["updatedAtMillis"] as? Number)?.toLong() ?: return null
        if (version != VERSION || kdf != KDF || iterations !in MIN_ITERATIONS..MAX_ITERATIONS || updatedAtMillis <= 0L) {
            return null
        }
        return EncryptedApiKeyEnvelope(
            version = version,
            kdf = kdf,
            iterations = iterations,
            salt = salt,
            iv = iv,
            ciphertext = ciphertext,
            updatedAtMillis = updatedAtMillis
        )
    }

    private fun deriveKey(passphrase: String, salt: ByteArray, iterations: Int): ByteArray {
        val chars = passphrase.toCharArray()
        val spec = PBEKeySpec(chars, salt, iterations, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance(KDF).generateSecret(spec).encoded
        } finally {
            chars.fill('\u0000')
            spec.clearPassword()
        }
    }
}
