package com.maksimowiczm.findmyip.app.ui.shared.utility

import android.content.Context
import android.text.format.DateFormat
import com.maksimowiczm.findmyip.core.infrastructure.defaultLocale
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.datetime.LocalDateTime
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
}
