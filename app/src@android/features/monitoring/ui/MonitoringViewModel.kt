package com.maksimowiczm.findmyip.features.monitoring.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksimowiczm.findmyip.features.monitoring.domain.PeriodicWorkSchedule
import com.maksimowiczm.findmyip.features.monitoring.domain.PeriodicWorkScheduler
import kotlin.time.Duration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class MonitoringViewModel(
    private val periodicWorkScheduler: PeriodicWorkScheduler,
) : ViewModel() {
    val uiState: StateFlow<MonitoringUiState>
        field = MutableStateFlow(MonitoringUiState())

    init {
        viewModelScope.launch {
            periodicWorkScheduler.status.collect { schedule ->
                when (schedule) {
                    PeriodicWorkSchedule.Disabled -> {
                        uiState.update { it.copy(isPeriodicChecksEnabled = false) }
                    }
                    is PeriodicWorkSchedule.RepeatInterval -> {
                        uiState.update {
                            it.copy(
                                isPeriodicChecksEnabled = true,
                                periodicCheckInterval = schedule.interval,
                            )
                        }
                    }
                }
            }
        }
    }

    fun togglePeriodicChecks(enabled: Boolean) {
        viewModelScope.launch {
            val currentInterval = uiState.value.periodicCheckInterval
            val schedule =
                if (enabled) PeriodicWorkSchedule.RepeatInterval(currentInterval)
                else PeriodicWorkSchedule.Disabled
            periodicWorkScheduler.schedule(schedule)
        }
    }

    fun setPeriodicCheckInterval(interval: Duration) {
        viewModelScope.launch {
            uiState.update { it.copy(periodicCheckInterval = interval) }
            if (uiState.value.isPeriodicChecksEnabled) {
                periodicWorkScheduler.schedule(PeriodicWorkSchedule.RepeatInterval(interval))
            }
        }
    }
}
