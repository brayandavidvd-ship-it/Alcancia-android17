package com.example.util

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * PBKDF2WithHmacSHA1 hasher for the 4-digit app lock PIN.
 * Stored format: "v1$saltBase64$hashBase64" using Base64.NO_WRAP.
 */
object PinHasher {
    private const val VERSION_PREFIX = "v1"
    private const val ALGORITHM = "PBKDF2WithHmacSHA1"
    private const val SALT_BYTES = 16
    private const val ITERATIONS = 10_000
    private const val KEY_LENGTH_BITS = 256

    fun isLegacyPlainPin(value: String): Boolean {
        return value.length == 4 && value.all { it.isDigit() }
    }

    fun isHashed(value: String): Boolean {
        if (!value.startsWith("$VERSION_PREFIX\$")) return false
        val parts = value.split('$')
        return parts.size == 3 && parts[1].isNotEmpty() && parts[2].isNotEmpty()
    }

    fun hashPin(pin: String): String {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val hash = deriveKey(pin, salt)
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = Base64.encodeToString(hash, Base64.NO_WRAP)
        return "$VERSION_PREFIX\$$saltB64\$$hashB64"
    }

    fun verify(pin: String, stored: String): Boolean {
        if (stored.isEmpty()) return false
        return if (isHashed(stored)) {
            try {
                val parts = stored.split('$')
                val salt = Base64.decode(parts[1], Base64.NO_WRAP)
                val expectedHash = Base64.decode(parts[2], Base64.NO_WRAP)
                val actualHash = deriveKey(pin, salt)
                MessageDigest.isEqual(expectedHash, actualHash)
            } catch (_: Exception) {
                false
            }
        } else {
            MessageDigest.isEqual(
                pin.toByteArray(Charsets.UTF_8),
                stored.toByteArray(Charsets.UTF_8)
            )
        }
    }

    private fun deriveKey(pin: String, salt: ByteArray): ByteArray {
        val chars = pin.toCharArray()
        val spec = PBEKeySpec(chars, salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(ALGORITHM)
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            chars.fill('\u0000')
        }
    }
}
