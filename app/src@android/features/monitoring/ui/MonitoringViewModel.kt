package com.maksimowiczm.findmyip.features.monitoring.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksimowiczm.findmyip.features.monitoring.domain.BackgroundServiceScheduler
import com.maksimowiczm.findmyip.features.monitoring.domain.BackgroundServiceStatus
import com.maksimowiczm.findmyip.features.monitoring.domain.PeriodicWorkSchedule
import com.maksimowiczm.findmyip.features.monitoring.domain.PeriodicWorkScheduler
import kotlin.time.Duration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class MonitoringViewModel(
    private val periodicWorkScheduler: PeriodicWorkScheduler,
    private val backgroundServiceScheduler: BackgroundServiceScheduler,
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

        viewModelScope.launch {
            backgroundServiceScheduler.status.collect { status ->
                when (status) {
                    BackgroundServiceStatus.Disabled -> {
                        uiState.update { it.copy(isBackgroundServiceEnabled = false) }
                    }
                    BackgroundServiceStatus.Active -> {
                        uiState.update { it.copy(isBackgroundServiceEnabled = true) }
                    }
                }
            }
        }
    }

    fun toggleBackgroundService(enabled: Boolean) {
        viewModelScope.launch {
            val status =
                if (enabled) BackgroundServiceStatus.Active else BackgroundServiceStatus.Disabled
            backgroundServiceScheduler.schedule(status)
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
