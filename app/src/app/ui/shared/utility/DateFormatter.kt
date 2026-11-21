package com.maksimowiczm.findmyip.app.ui.shared.utility

import androidx.compose.runtime.*
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

interface DateFormatter {
    /**
     * Formats the specified [dateTime] as a localized date and time including seconds.
     *
     * For example, in English (US), this could return "April 21, 2025, 2:30:45 PM".
     */
    fun formatDateTime(dateTime: LocalDateTime): String
}

expect class DateFormatterImpl : DateFormatter {
    override fun formatDateTime(dateTime: LocalDateTime): String
}

/**
 * A minimal, locale-independent [DateFormatter] implementation used as a fallback when no
 * platform-specific formatter has been provided (e.g. in previews or before composition locals are
 * set up). It does not respect the system locale.
 */
private val defaultDateFormatter: DateFormatter =
    object : DateFormatter {
        private fun String.capitalizeFirst() = lowercase().replaceFirstChar { it.uppercase() }

        private fun monthName(date: LocalDate): String = date.month.name.capitalizeFirst()

        private fun Int.pad2(): String = toString().padStart(2, '0')

        fun formatDateShort(date: LocalDate): String = "${date.day} ${monthName(date)} ${date.year}"

        fun formatTime(time: LocalTime): String =
            "${time.hour.pad2()}:${time.minute.pad2()}:${time.second.pad2()}"

        override fun formatDateTime(dateTime: LocalDateTime): String =
            "${formatDateShort(dateTime.date)}, ${formatTime(dateTime.time)}"
    }

val LocalDateFormatter = staticCompositionLocalOf { defaultDateFormatter }
