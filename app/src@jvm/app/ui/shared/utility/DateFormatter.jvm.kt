package com.maksimowiczm.findmyip.app.ui.shared.utility

import com.ibm.icu.text.DateIntervalFormat
import com.ibm.icu.util.DateInterval
import com.ibm.icu.util.TimeZone as IcuTimeZone
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toJavaLocalDateTime

actual object DateFormatterImpl : DateFormatter {
    actual override fun formatDateTime(dateTime: LocalDateTime): String =
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.LONG, FormatStyle.MEDIUM)
            .format(dateTime.toJavaLocalDateTime())

    actual override fun formatDateRange(
        start: LocalDate,
        end: LocalDate,
        includeYear: Boolean,
    ): String {
        val skeleton = if (includeYear) "yMMMd" else "MMMd"
        val formatter =
            DateIntervalFormat.getInstance(skeleton).apply {
                timeZone = IcuTimeZone.getTimeZone("UTC")
            }
        val startMs = start.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
        val endMs = end.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
        return formatter.format(DateInterval(minOf(startMs, endMs), maxOf(startMs, endMs)))
    }
}
