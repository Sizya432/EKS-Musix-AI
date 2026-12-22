package com.example.data

import android.util.Base64
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object AdminPasswordHasher {
    const val MIN_ADMIN_PASSWORD_LENGTH = 8
    const val DEFAULT_ITERATIONS = 120_000
    private const val SALT_BYTES = 16
    private const val KEY_BITS = 256
    private const val ALGO_SHA256 = "PBKDF2WithHmacSHA256"
    private const val ALGO_SHA1_LEGACY = "PBKDF2WithHmacSHA1"

    private val secureRandom = SecureRandom()

    data class HashedPassword(
        val passwordHash: String,
        val salt: String,
        val iterations: Long,
        val algorithm: String
    )

    fun createHash(rawPassword: String): HashedPassword {
        require(rawPassword.length >= MIN_ADMIN_PASSWORD_LENGTH) {
            "Admin password must be at least $MIN_ADMIN_PASSWORD_LENGTH characters."
        }
        val saltBytes = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(saltBytes)
        val (algorithm, factory) = resolveKeyFactory(preferred = ALGO_SHA256)
        val derived = deriveKey(factory, rawPassword, saltBytes, DEFAULT_ITERATIONS)
        return HashedPassword(
            passwordHash = Base64.encodeToString(derived, Base64.NO_WRAP),
            salt = Base64.encodeToString(saltBytes, Base64.NO_WRAP),
            iterations = DEFAULT_ITERATIONS.toLong(),
            algorithm = algorithm
        )
    }

    fun verify(rawPassword: String, lock: AdminSecurityLock): Boolean {
        if (rawPassword.isEmpty() || lock.passwordHash.isBlank() || lock.salt.isBlank()) return false
        val iterations = lock.iterations.toInt().coerceIn(100_000, 500_000)
        val algo = if (lock.algorithm == ALGO_SHA1_LEGACY) ALGO_SHA1_LEGACY else ALGO_SHA256
        return try {
            val saltBytes = Base64.decode(lock.salt, Base64.NO_WRAP)
            val expectedBytes = Base64.decode(lock.passwordHash, Base64.NO_WRAP)
            val factory = SecretKeyFactory.getInstance(algo)
            val actualBytes = deriveKey(factory, rawPassword, saltBytes, iterations)
            MessageDigest.isEqual(expectedBytes, actualBytes)
        } catch (_: Exception) {
            false
        }
    }

    private fun resolveKeyFactory(preferred: String): Pair<String, SecretKeyFactory> {
        return try {
            preferred to SecretKeyFactory.getInstance(preferred)
        } catch (_: NoSuchAlgorithmException) {
            ALGO_SHA1_LEGACY to SecretKeyFactory.getInstance(ALGO_SHA1_LEGACY)
        }
    }

    private fun deriveKey(
        factory: SecretKeyFactory,
        password: String,
        salt: ByteArray,
        iterations: Int
    ): ByteArray {
        val chars = password.toCharArray()
        val spec = PBEKeySpec(chars, salt, iterations, KEY_BITS)
        return try {
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            chars.fill('\u0000')
        }
    }
}
