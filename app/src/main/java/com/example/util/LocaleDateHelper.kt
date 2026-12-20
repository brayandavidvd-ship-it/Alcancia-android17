package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Dynamic locale-aware date, month, weekday, and number formatting helpers.
 * Keeps Spanish (es-MX) as the default and updates immediately when switching to English.
 */
object LocaleDateHelper {
    fun localeFor(languageCode: String): Locale =
        if (languageCode == "en") Locale.ENGLISH else Locale("es", "MX")

    fun formatMonthYear(cal: Calendar, languageCode: String): String {
        val locale = localeFor(languageCode)
        val raw = SimpleDateFormat("MMMM yyyy", locale).format(cal.time)
        return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    }

    fun formatShortMonthYear(cal: Calendar, languageCode: String): String {
        val locale = localeFor(languageCode)
        return SimpleDateFormat("MMM yyyy", locale)
            .format(cal.time)
            .replace(".", "")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    }

    fun formatMonthShort(monthZeroBased: Int, languageCode: String): String {
        val locale = localeFor(languageCode)
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.MONTH, monthZeroBased)
        }
        return SimpleDateFormat("MMM", locale)
            .format(cal.time)
            .replace(".", "")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    }

    fun formatShortDate(dateMillis: Long, languageCode: String): String {
        val locale = localeFor(languageCode)
        val pattern = if (languageCode == "en") "MMM d, yyyy" else "d MMM yyyy"
        return SimpleDateFormat(pattern, locale).format(Date(dateMillis))
    }

    fun formatLongDate(dateMillis: Long, languageCode: String): String {
        val locale = localeFor(languageCode)
        val pattern = if (languageCode == "en") "MMMM d, yyyy" else "d 'de' MMMM, yyyy"
        return SimpleDateFormat(pattern, locale).format(Date(dateMillis))
    }

    fun formatDayGroupHeader(dateMillis: Long, languageCode: String): String {
        val locale = localeFor(languageCode)
        val dayFormat = SimpleDateFormat("yyyyMMdd", Locale.US)
        val todayCal = Calendar.getInstance()
        val yesterdayCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        val key = dayFormat.format(Date(dateMillis))
        val todayKey = dayFormat.format(todayCal.time)
        val yesterdayKey = dayFormat.format(yesterdayCal.time)

        val dayPartPattern = if (languageCode == "en") "MMMM d" else "d 'de' MMMM"
        val fullPattern = if (languageCode == "en") "EEEE, MMMM d" else "EEEE, d 'de' MMMM"

        return when (key) {
            todayKey -> {
                val prefix = if (languageCode == "en") "Today, " else "Hoy, "
                prefix + SimpleDateFormat(dayPartPattern, locale).format(Date(dateMillis))
            }
            yesterdayKey -> {
                val prefix = if (languageCode == "en") "Yesterday, " else "Ayer, "
                prefix + SimpleDateFormat(dayPartPattern, locale).format(Date(dateMillis))
            }
            else -> {
                val formatted = SimpleDateFormat(fullPattern, locale).format(Date(dateMillis))
                formatted.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
            }
        }
    }

    fun weekdayInitialsMondayFirst(languageCode: String): List<String> =
        if (languageCode == "en") {
            listOf("M", "T", "W", "T", "F", "S", "S")
        } else {
            listOf("L", "M", "M", "J", "V", "S", "D")
        }

    fun formatNumber(amount: Double, languageCode: String, minDecimals: Int = 2, maxDecimals: Int = 2): String {
        val formatter = NumberFormat.getNumberInstance(localeFor(languageCode)).apply {
            minimumFractionDigits = minDecimals
            maximumFractionDigits = maxDecimals
        }
        return formatter.format(amount)
    }
}
