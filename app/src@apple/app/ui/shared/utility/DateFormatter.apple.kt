package com.maksimowiczm.findmyip.app.ui.shared.utility

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toInstant
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterLongStyle
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSDateIntervalFormatter
import platform.Foundation.NSTimeZone
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.timeZoneForSecondsFromGMT

actual object DateFormatterImpl : DateFormatter {
    actual override fun formatDateTime(dateTime: LocalDateTime): String {
        val formatter =
            NSDateFormatter().apply {
                dateStyle = NSDateFormatterLongStyle
                timeStyle = NSDateFormatterMediumStyle
                timeZone = NSTimeZone.timeZoneForSecondsFromGMT(0)
            }
        val date =
            NSDate.dateWithTimeIntervalSince1970(
                dateTime.toInstant(TimeZone.UTC).epochSeconds.toDouble(),
            )
        return formatter.stringFromDate(date)
    }

    actual override fun formatDateRange(
        start: LocalDate,
        end: LocalDate,
        includeYear: Boolean,
    ): String {
        val formatter =
            NSDateIntervalFormatter().apply {
                dateTemplate = if (includeYear) "yMMMd" else "MMMd"
                timeZone = NSTimeZone.timeZoneForSecondsFromGMT(0)
            }
        val (from, to) = if (start <= end) start to end else end to start
        val startDate =
            NSDate.dateWithTimeIntervalSince1970(
                from.atStartOfDayIn(TimeZone.UTC).epochSeconds.toDouble(),
            )
        val endDate =
            NSDate.dateWithTimeIntervalSince1970(
                to.atStartOfDayIn(TimeZone.UTC).epochSeconds.toDouble(),
            )
        return formatter.stringFromDate(startDate, toDate = endDate)
    }
}
