package com.maksimowiczm.findmyip.features.home

import androidx.compose.runtime.*
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

@Immutable
internal data class HomeUiState(
    val current: List<CurrentIpAddressEntry>,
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
    val transports: List<Transport>,
)

@Immutable
internal sealed interface CurrentIpAddressEntry {
    val uniqueId: String
    val provider: String?

    @Immutable
    data class Success(
        override val uniqueId: String,
        override val provider: String?,
        val timestamp: LocalDateTime,
        val address: IpAddress,
        val transports: List<Transport>,
    ) : CurrentIpAddressEntry

    @Immutable
    data class Error(
        override val uniqueId: String,
        override val provider: String?,
        val stackTrace: String?,
    ) : CurrentIpAddressEntry
}

@Immutable
internal data class SearchFilter(
    val transportsAny: Set<Transport> = emptySet(),
    val transportsAll: Set<Transport> = emptySet(),
    val dateRange: DateRange? = null,
    val providerIds: Set<ProviderId> = emptySet(),
)

@Immutable
internal data class DateRange(
    val start: LocalDate,
    val end: LocalDate,
)
