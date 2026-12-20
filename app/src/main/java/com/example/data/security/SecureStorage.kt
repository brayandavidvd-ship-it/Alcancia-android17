package com.example.data.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

enum class AiProvider(val id: String, val displayName: String) {
    GEMINI("GEMINI", "Gemini"),
    OPENAI_COMPATIBLE("OPENAI_COMPATIBLE", "OpenAI compatible"),
    OPENROUTER("OPENROUTER", "OpenRouter");

    companion object {
        fun fromId(id: String?): AiProvider =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: GEMINI
    }
}

/**
 * Secure on-device encrypted storage for sensitive API keys (per cloud AI provider).
 * Uses Android KeyStore with hardware-backed AES-256/GCM encryption.
 * Raw keys are never stored in Room, SQLite, backups, logs, or exports.
 */
object SecureStorage {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "Alcancia_GeminiApiKey"
    private const val PREFS_NAME = "alcancia_secure_storage"
    private const val PREF_ENCRYPTED_API_KEY = "encrypted_gemini_api_key"
    private const val PREF_ENCRYPTED_OPENAI_KEY = "encrypted_openai_api_key"
    private const val PREF_ENCRYPTED_OPENROUTER_KEY = "encrypted_openrouter_api_key"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_IV_LENGTH = 12
    private const val GCM_TAG_LENGTH = 128

    @Synchronized
    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        if (keyStore.containsAlias(KEY_ALIAS)) {
            val entry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
            if (entry != null) return entry.secretKey
        }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun prefKeyFor(provider: AiProvider): String = when (provider) {
        AiProvider.GEMINI -> PREF_ENCRYPTED_API_KEY
        AiProvider.OPENAI_COMPATIBLE -> PREF_ENCRYPTED_OPENAI_KEY
        AiProvider.OPENROUTER -> PREF_ENCRYPTED_OPENROUTER_KEY
    }

    fun saveApiKey(context: Context, provider: AiProvider, apiKey: String) {
        val trimmed = apiKey.trim()
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val prefKey = prefKeyFor(provider)
        if (trimmed.isEmpty()) {
            prefs.edit().remove(prefKey).apply()
            return
        }

        try {
            val secretKey = getOrCreateSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val iv = cipher.iv
            val cipherText = cipher.doFinal(trimmed.toByteArray(Charsets.UTF_8))

            val combined = ByteArray(iv.size + cipherText.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(cipherText, 0, combined, iv.size, cipherText.size)

            val base64Payload = Base64.encodeToString(combined, Base64.NO_WRAP)
            prefs.edit().putString(prefKey, base64Payload).apply()
        } catch (_: Exception) {
            // Avoid leaking sensitive values or crashing on KeyStore edge cases
        }
    }

    fun getApiKey(context: Context, provider: AiProvider): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val payload = prefs.getString(prefKeyFor(provider), null) ?: return ""

        return try {
            val combined = Base64.decode(payload, Base64.NO_WRAP)
            if (combined.size < GCM_IV_LENGTH) return ""

            val iv = ByteArray(GCM_IV_LENGTH)
            val cipherText = ByteArray(combined.size - GCM_IV_LENGTH)
            System.arraycopy(combined, 0, iv, 0, GCM_IV_LENGTH)
            System.arraycopy(combined, GCM_IV_LENGTH, cipherText, 0, cipherText.size)

            val secretKey = getOrCreateSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
            val plainBytes = cipher.doFinal(cipherText)
            String(plainBytes, Charsets.UTF_8)
        } catch (_: Exception) {
            ""
        }
    }

    fun hasApiKey(context: Context, provider: AiProvider): Boolean =
        getApiKey(context, provider).isNotBlank()

    fun clearApiKey(context: Context, provider: AiProvider) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(prefKeyFor(provider)).apply()
    }

    // Backwards-compatible Gemini helpers
    fun saveGeminiApiKey(context: Context, apiKey: String) =
        saveApiKey(context, AiProvider.GEMINI, apiKey)

    fun getGeminiApiKey(context: Context): String =
        getApiKey(context, AiProvider.GEMINI)

    fun hasGeminiApiKey(context: Context): Boolean =
        hasApiKey(context, AiProvider.GEMINI)

    fun clearGeminiApiKey(context: Context) =
        clearApiKey(context, AiProvider.GEMINI)
}
