package com.example.data.security

import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import java.util.Locale

/**
 * Lightweight SharedPreferences store for non-Room preferences:
 * - Immediate ES/EN language selection
 * - Active multi-API cloud provider, model per provider, and OpenAI-compatible endpoint
 * Keeps Room schemas and migrations completely untouched.
 */
object AppPreferences {
    private const val PREFS_NAME = "alcancia_extra_prefs"

    private const val KEY_APP_LANGUAGE = "app_language" // "es" or "en"
    private const val KEY_AI_PROVIDER = "active_ai_provider"
    private const val KEY_OPENAI_BASE_URL = "openai_base_url"
    private const val KEY_OPENAI_MODEL = "openai_model"
    private const val KEY_OPENROUTER_MODEL = "openrouter_model"
    private const val KEY_OFFLINE_MODE = "offline_mode_enabled"

    const val DEFAULT_OPENAI_BASE_URL = "https://api.openai.com/v1"
    const val DEFAULT_OPENAI_MODEL = "gpt-4o-mini"
    const val DEFAULT_OPENROUTER_MODEL = "google/gemini-2.0-flash-001"
    const val OPENROUTER_BASE_URL = "https://openrouter.ai/api/v1"

    fun getAppLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val stored = prefs.getString(KEY_APP_LANGUAGE, null)
        return if (stored == "en") "en" else "es"
    }

    fun setAppLanguage(context: Context, languageCode: String) {
        val normalized = if (languageCode.lowercase(Locale.ROOT).startsWith("en")) "en" else "es"
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_APP_LANGUAGE, normalized)
            .commit()
        applyDefaultLocale(normalized)
    }

    fun localeFor(languageCode: String): Locale =
        if (languageCode == "en") Locale.ENGLISH else Locale("es", "MX")

    fun applyDefaultLocale(languageCode: String) {
        Locale.setDefault(localeFor(languageCode))
    }

    fun buildLocalizedConfiguration(baseConfig: Configuration, languageCode: String): Configuration {
        val locale = localeFor(languageCode)
        val config = Configuration(baseConfig)
        config.setLocale(locale)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocales(android.os.LocaleList(locale))
        }
        return config
    }

    fun createLocalizedContext(base: Context, languageCode: String): Context {
        applyDefaultLocale(languageCode)
        val config = buildLocalizedConfiguration(base.resources.configuration, languageCode)
        val configContext = base.createConfigurationContext(config)
        return object : ContextWrapper(base) {
            override fun getResources(): Resources = configContext.resources
            override fun getAssets(): AssetManager = configContext.assets
            override fun createConfigurationContext(overrideConfiguration: Configuration): Context =
                configContext.createConfigurationContext(overrideConfiguration)
        }
    }

    fun getActiveAiProvider(context: Context): AiProvider {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AiProvider.fromId(prefs.getString(KEY_AI_PROVIDER, AiProvider.GEMINI.id))
    }

    fun setActiveAiProvider(context: Context, provider: AiProvider) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_AI_PROVIDER, provider.id)
            .apply()
    }

    fun getOpenAiBaseUrl(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_OPENAI_BASE_URL, DEFAULT_OPENAI_BASE_URL)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: DEFAULT_OPENAI_BASE_URL
    }

    fun setOpenAiBaseUrl(context: Context, url: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_OPENAI_BASE_URL, url.trim())
            .apply()
    }

    fun getOpenAiModel(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_OPENAI_MODEL, DEFAULT_OPENAI_MODEL)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: DEFAULT_OPENAI_MODEL
    }

    fun setOpenAiModel(context: Context, model: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_OPENAI_MODEL, model.trim())
            .apply()
    }

    fun getOpenRouterModel(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_OPENROUTER_MODEL, DEFAULT_OPENROUTER_MODEL)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: DEFAULT_OPENROUTER_MODEL
    }

    fun setOpenRouterModel(context: Context, model: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_OPENROUTER_MODEL, model.trim())
            .apply()
    }

    fun isOfflineMode(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_OFFLINE_MODE, false)
    }

    fun setOfflineMode(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_OFFLINE_MODE, enabled)
            .apply()
    }
}
