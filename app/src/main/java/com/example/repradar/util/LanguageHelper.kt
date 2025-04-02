package com.example.repradar.util

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.os.ConfigurationCompat
import androidx.core.os.LocaleListCompat
import java.util.*

object LanguageHelper {
    // Map language names to their ISO language codes
    private val languageCodes = mapOf(
        "English" to "en",
        "Spanish" to "es",
        "French" to "fr",
        "German" to "de",
        "Chinese" to "zh",
        "Japanese" to "ja"
    )

    // Set the application-wide locale
    fun setLocale(context: Context, language: String) {
        val localeCode = languageCodes[language] ?: "en"
        val locale = Locale(localeCode)

        // Update AppCompatDelegate (works for API 24+)
        val localeList = LocaleListCompat.create(locale)
        AppCompatDelegate.setApplicationLocales(localeList)

        // For earlier APIs, we need to update the configuration directly
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            val resources = context.resources
            val configuration = Configuration(resources.configuration)
            configuration.setLocale(locale)
            context.createConfigurationContext(configuration)
            resources.updateConfiguration(configuration, resources.displayMetrics)
        }
    }

    // Get the current language setting name from the current locale
    fun getCurrentLanguage(context: Context): String {
        val currentLocale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.resources.configuration.locales[0]
        } else {
            context.resources.configuration.locale
        }

        // Convert language code to language name
        return languageCodes.entries.firstOrNull {
            it.value == currentLocale.language
        }?.key ?: "English" // Default to English if not found
    }
}

// Composable to observe and apply language changes
@Composable
fun LanguageEffect(language: String) {
    val context = LocalContext.current

    LaunchedEffect(language) {
        LanguageHelper.setLocale(context, language)
    }
}