package com.maksimowiczm.findmyip.features.home

import androidx.compose.runtime.*
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionType
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

@Immutable
internal data class HomeUiState(
    val current: List<IpAddressEntry>,
    val recent: List<IpAddressEntry>,
    val searchHistory: List<String>,
    val providers: List<ProviderOption>,
    val searchFilter: SearchFilter,
    val isRefreshing: Boolean,
    val isSearchActive: Boolean,
)

@Immutable
internal data class ProviderOption(
    val id: ProviderId,
    val name: String,
)

@Immutable
internal data class IpAddressEntry(
    val uniqueId: String,
    val provider: String?,
    val timestamp: LocalDateTime,
    val address: IpAddress,
    val connectionType: ConnectionType,
)

@Immutable
internal data class SearchFilter(
    val connectionTypes: Set<ConnectionType> = emptySet(),
    val dateRange: DateRange? = null,
    val providerIds: Set<ProviderId> = emptySet(),
)

@Immutable
internal data class DateRange(
    val start: LocalDate,
    val end: LocalDate,
)
