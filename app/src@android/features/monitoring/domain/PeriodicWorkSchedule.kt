package com.maksimowiczm.findmyip.features.monitoring.domain

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

sealed interface PeriodicWorkSchedule {
    data object Disabled : PeriodicWorkSchedule

    data class RepeatInterval(val interval: Duration) : PeriodicWorkSchedule {
        init {
            require(interval.isFinite())
            require(interval >= 15.minutes)
        }
    }
}
