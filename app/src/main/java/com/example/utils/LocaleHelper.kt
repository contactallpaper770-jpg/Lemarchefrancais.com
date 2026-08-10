package com.example.utils

import android.app.LocaleManager
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.LocaleList
import androidx.core.os.ConfigurationCompat
import com.example.config.AppConfig
import java.util.Locale

enum class AppLanguage(val code: String, val label: String) {
    AUTO("auto", "Automatique"),
    FRENCH("fr", "Français"),
    HEBREW("he", "עברית"),
    ENGLISH("en", "English");

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: AUTO
        }
    }
}

object LocaleHelper {
    private const val PREFS_NAME = "le_marche_prefs"
    private const val KEY_LANGUAGE = "selected_language"

    fun getSelectedLanguage(context: Context): AppLanguage {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val code = prefs.getString(KEY_LANGUAGE, AppLanguage.AUTO.code) ?: AppLanguage.AUTO.code
        return AppLanguage.fromCode(code)
    }

    fun setSelectedLanguage(context: Context, language: AppLanguage) {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    /**
     * Resolves effective 2-letter language code ("fr", "he", "en")
     */
    fun getEffectiveLanguageCode(context: Context): String {
        val selected = getSelectedLanguage(context)
        if (selected != AppLanguage.AUTO) {
            return selected.code
        }

        val deviceLocale = getDevicePrimaryLocale(context)
        val lang = deviceLocale.language.lowercase(Locale.ROOT)

        return when (lang) {
            "fr" -> "fr"
            "he", "iw" -> "he"
            "en" -> "en"
            else -> AppConfig.FALLBACK_LANGUAGE
        }
    }

    fun isRtl(context: Context): Boolean {
        val code = getEffectiveLanguageCode(context)
        return code == "he" || code == "iw" || code == "ar"
    }

    private fun getDevicePrimaryLocale(context: Context): Locale {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = context.getSystemService(LocaleManager::class.java)
            val locales: LocaleList? = localeManager?.systemLocales
            if (locales != null && !locales.isEmpty) {
                locales.get(0)
            } else {
                context.resources.configuration.locales.get(0)
            }
        } else {
            val locales = ConfigurationCompat.getLocales(context.resources.configuration)
            if (!locales.isEmpty) locales.get(0) ?: Locale.getDefault() else Locale.getDefault()
        }
    }

    /**
     * Prepares target URL considering language settings
     */
    fun buildLocalizedUrl(baseUrl: String, context: Context): String {
        val langCode = getEffectiveLanguageCode(context)
        return if (langCode == "fr") {
            baseUrl
        } else {
            if (baseUrl.contains("?")) {
                "$baseUrl&locale=$langCode"
            } else {
                "$baseUrl?locale=$langCode"
            }
        }
    }
}
