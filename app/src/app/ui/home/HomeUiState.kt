package com.maksimowiczm.findmyip.app.ui.home

import androidx.compose.runtime.*
import com.maksimowiczm.findmyip.core.domain.ConnectionType
import com.maksimowiczm.findmyip.core.domain.IpAddress
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

@Immutable
internal data class HomeUiState(
    val current: List<IpAddressEntry>,
    val recent: List<IpAddressEntry>,
    val searchHistory: List<String>,
    val searchFilter: SearchFilter,
    val isRefreshing: Boolean,
)

@Immutable
internal data class IpAddressEntry(
    val timestamp: LocalDateTime,
    val address: IpAddress,
    val connectionType: ConnectionType,
)

@Immutable
data class SearchFilter(
    val connectionTypes: Set<ConnectionType>,
    val dateRange: DateRange?,
)

@Immutable
data class DateRange(
    val start: LocalDate,
    val end: LocalDate,
)
