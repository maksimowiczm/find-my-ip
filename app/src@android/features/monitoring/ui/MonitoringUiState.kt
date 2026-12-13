package com.maksimowiczm.findmyip.features.monitoring.ui

import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

internal data class MonitoringUiState(
    val isBackgroundServiceEnabled: Boolean = false,
    val isPeriodicChecksEnabled: Boolean = false,
    val periodicCheckInterval: Duration = 15.minutes,
) {
    companion object {
        val predefinedIntervals =
            arrayOf(
                15.minutes,
                1.hours,
                4.hours,
                8.hours,
                12.hours,
                24.hours,
            )
    }
}
