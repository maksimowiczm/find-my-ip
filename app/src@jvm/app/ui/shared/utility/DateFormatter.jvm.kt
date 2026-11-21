package com.maksimowiczm.findmyip.app.ui.shared.utility

import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toJavaLocalDateTime

actual object DateFormatterImpl : DateFormatter {
    actual override fun formatDateTime(dateTime: LocalDateTime): String =
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.LONG, FormatStyle.MEDIUM)
            .format(dateTime.toJavaLocalDateTime())
}
