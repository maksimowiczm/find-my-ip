package com.maksimowiczm.findmyip.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksimowiczm.findmyip.core.application.GetProviderIpAddressUseCase
import com.maksimowiczm.findmyip.core.domain.ProviderId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

internal class HomeViewModel(
    getProviderIpAddressUseCase: GetProviderIpAddressUseCase,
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
                ),
            )

    init {
        viewModelScope.launch {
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

            uiState.value =
                HomeUiState(
                    current = listOf(ipAddress),
                    recent = emptyList(),
                    searchHistory = emptyList(),
                    searchFilter =
                        SearchFilter(
                            connectionTypes = emptySet(),
                            dateRange = null,
                        ),
                )
        }
    }

    fun updateSearchFilter(searchFilter: SearchFilter) {
        uiState.value = uiState.value.copy(searchFilter = searchFilter)
    }
}
