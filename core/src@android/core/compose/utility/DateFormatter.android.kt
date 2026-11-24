package com.maksimowiczm.core.compose.utility

import android.content.Context
import android.icu.text.DateIntervalFormat
import android.icu.util.DateInterval
import android.icu.util.ULocale
import android.text.format.DateFormat
import androidx.appcompat.app.AppCompatDelegate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toJavaLocalDateTime

actual class DateFormatterImpl(private val context: Context) : DateFormatter {
    private val defaultLocale: Locale
        get() = context.defaultLocale

    actual override fun formatDateTime(dateTime: LocalDateTime): String {
        val pattern =
            if (DateFormat.is24HourFormat(context)) "d MMMM yyyy, HH:mm:ss"
            else "d MMMM yyyy, hh:mm:ss a"

        return DateTimeFormatter.ofPattern(pattern, defaultLocale)
            .format(dateTime.toJavaLocalDateTime())
    }

    actual override fun formatDateRange(
        start: LocalDate,
        end: LocalDate,
        includeYear: Boolean,
    ): String {
        val uLocale = ULocale.forLocale(defaultLocale)
        val zone = TimeZone.currentSystemDefault()
        val skeleton = if (includeYear) "yMMMd" else "MMMd"
        val formatter = DateIntervalFormat.getInstance(skeleton, uLocale)

        val startMs = start.atStartOfDayIn(zone).toEpochMilliseconds()
        val endMs = end.atStartOfDayIn(zone).toEpochMilliseconds()

        return formatter.format(DateInterval(minOf(startMs, endMs), maxOf(startMs, endMs)))
    }
}

val Context.defaultLocale: Locale
    get() {
        val compat = AppCompatDelegate.getApplicationLocales()
        if (!compat.isEmpty) {
            for (i in 0 until compat.size()) {
                val locale = compat.get(i) ?: continue
                return locale
            }
        }

        val config = resources.configuration.locales
        if (!config.isEmpty) {
            for (i in 0 until config.size()) {
                val locale = config.get(i) ?: continue
                return locale
            }
        }

        val fallback = Locale.getDefault()

        return fallback
    }
