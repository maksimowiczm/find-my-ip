package com.maksimowiczm.findmyip.capabilities.resources

import androidx.compose.runtime.*
import com.maksimowiczm.findmyip.resources.*
import kotlin.time.Duration
import org.jetbrains.compose.resources.pluralStringResource

@Composable
fun Duration.stringResource(): String {
    val days = inWholeDays
    val hours = inWholeHours % 24
    val minutes = inWholeMinutes % 60
    val seconds = inWholeSeconds % 60
    val parts = mutableListOf<String>()

    if (days > 0) {
        parts += pluralStringResource(Res.plurals.duration_days, days.toInt(), days)
    }
    if (hours > 0) {
        parts += pluralStringResource(Res.plurals.duration_hours, hours.toInt(), hours)
    }
    if (minutes > 0) {
        parts += pluralStringResource(Res.plurals.duration_minutes, minutes.toInt(), minutes)
    }
    if (seconds > 0 || parts.isEmpty()) {
        parts += pluralStringResource(Res.plurals.duration_seconds, seconds.toInt(), seconds)
    }

    return parts.joinToString(" ")
}
