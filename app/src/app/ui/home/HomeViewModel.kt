package com.maksimowiczm.findmyip.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksimowiczm.findmyip.core.application.GetProviderIpAddressUseCase
import com.maksimowiczm.findmyip.core.domain.ConnectionTypeObserver
import com.maksimowiczm.findmyip.core.domain.ProviderId
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

internal class HomeViewModel(
    private val getProviderIpAddressUseCase: GetProviderIpAddressUseCase,
    connectionTypeObserver: ConnectionTypeObserver,
) : ViewModel() {
    val uiState: StateFlow<HomeUiState>
        field =
            MutableStateFlow(
                HomeUiState(
                    current = emptyList(),
                    recent = emptyList(),
                    searchHistory = emptyList(),
                    searchFilter =
                        SearchFilter(
                            connectionTypes = emptySet(),
                            dateRange = null,
                        ),
                    isRefreshing = false,
                ),
            )

    init {
        connectionTypeObserver.observe().onEach { refresh() }.launchIn(viewModelScope)
    }

    fun updateSearchFilter(searchFilter: SearchFilter) {
        uiState.update { it.copy(searchFilter = searchFilter) }
    }

    fun refresh() {
        viewModelScope.launch {
            withTimeout(5.seconds) {
                uiState.update { it.copy(isRefreshing = true) }

                delay(200.milliseconds)

                val ipAddress =
                    (getProviderIpAddressUseCase.get(ProviderId())
                            as GetProviderIpAddressUseCase.Result.Success)
                        .let {
                            IpAddressEntry(
                                timestamp =
                                    it.record.timestamp.toLocalDateTime(
                                        TimeZone.currentSystemDefault(),
                                    ),
                                address = it.record.ipAddress,
                                connectionType = it.record.connectionType,
                            )
                        }

                uiState.update {
                    it.copy(
                        current = listOf(ipAddress),
                        isRefreshing = false,
                    )
                }
            }
        }
    }
}
