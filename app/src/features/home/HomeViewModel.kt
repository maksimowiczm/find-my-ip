package com.maksimowiczm.findmyip.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.maksimowiczm.findmyip.capabilities.monitoring.GetProviderIpAddressUseCase
import com.maksimowiczm.findmyip.capabilities.monitoring.RefreshProvidersUseCase
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.connection.domain.TransportsObserver
import com.maksimowiczm.findmyip.core.history.domain.AddressHistory
import com.maksimowiczm.findmyip.core.history.domain.HistoryRepository
import com.maksimowiczm.findmyip.core.history.domain.SearchQuery
import com.maksimowiczm.findmyip.core.history.domain.SearchQueryParser
import com.maksimowiczm.findmyip.core.provider.application.ProviderReadModel
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

internal class HomeViewModel(
    private val refreshProvidersUseCase: RefreshProvidersUseCase,
    providerReadModel: ProviderReadModel,
    historyRepository: HistoryRepository,
    transportsObserver: TransportsObserver,
    private val searchQueryParser: SearchQueryParser,
) : ViewModel() {
    private companion object {
        private val refreshTimeout = 30.seconds
    }

    private val isRefreshing = MutableStateFlow(false)
    private val current = MutableStateFlow<Map<ProviderId, CurrentIpAddressEntry>>(emptyMap())
    private val searchFilter = MutableStateFlow(SearchFilter())
    private val searchQuery = MutableStateFlow<SearchQuery>(SearchQuery.Blank)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val filteredHistory: Flow<PagingData<AddressHistory>> =
        combine(searchFilter, searchQuery) { filter, query -> filter to query }
            .flatMapLatest { [filter, query] ->
                val timeZone = TimeZone.currentSystemDefault()
                val range = filter.dateRange
                historyRepository.search(
                    query = query,
                    transportsAny = filter.transportsAny,
                    transportsAll = filter.transportsAll,
                    providerIds = filter.providerIds,
                    start = range?.start?.atStartOfDayIn(timeZone),
                    endExclusive = range?.end?.plus(DatePeriod(days = 1))?.atStartOfDayIn(timeZone),
                )
            }

    private val providerNameMap: Flow<Map<ProviderId, String>> =
        providerReadModel.observeAll().map { providers ->
            providers.associate { it.id to it.name }
        }

    val history: Flow<PagingData<IpAddressEntry>> = historyRepository.search().withProviderNames()

    val searchResults: Flow<PagingData<IpAddressEntry>> = filteredHistory.withProviderNames()

    val uiState: StateFlow<HomeUiState> =
        combine(
                isRefreshing,
                current,
                searchFilter,
                providerNameMap,
            ) { isRefreshing, current, filter, providerNames ->
                HomeUiState(
                    current = current.values.toList(),
                    providers = providerNames.map { [id, name] -> ProviderOption(id, name) },
                    isRefreshing = isRefreshing,
                    searchFilter = filter,
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5.seconds),
                initialValue =
                    HomeUiState(
                        current = emptyList(),
                        providers = emptyList(),
                        isRefreshing = false,
                        searchFilter = SearchFilter(),
                    ),
            )

    init {
        viewModelScope.launch {
            merge(transportsObserver.observe(), providerReadModel.observeAll()).collectLatest {
                refresh()
            }
        }
    }

    fun updateSearchFilter(searchFilter: SearchFilter) {
        this.searchFilter.update { searchFilter }
    }

    fun updateSearchQuery(query: String?) {
        searchQuery.value =
            if (query == null) SearchQuery.Blank
            else
                try {
                    searchQueryParser.parse(query)
                } catch (_: IllegalArgumentException) {
                    return
                }
    }

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                current.value =
                    refreshProvidersUseCase.refresh(refreshTimeout).associate { result ->
                        val provider = result.providerId
                        provider to
                            when (result) {
                                is GetProviderIpAddressUseCase.Result.Error ->
                                    CurrentIpAddressEntry.Error(
                                        uniqueId = provider.value.toString(),
                                        provider = result.providerName,
                                        stackTrace = result.throwable.stackTraceToString(),
                                    )

                                is GetProviderIpAddressUseCase.Result.Success -> {
                                    CurrentIpAddressEntry.Success(
                                        uniqueId = provider.value.toString(),
                                        provider = result.providerName,
                                        timestamp =
                                            result.timestamp.toLocalDateTime(
                                                TimeZone.currentSystemDefault(),
                                            ),
                                        address = result.ipAddress,
                                        transports = result.transports.prioritizePhysical(),
                                    )
                                }
                            }
                    }
            } finally {
                isRefreshing.value = false
            }
        }
    }

    private fun Flow<PagingData<AddressHistory>>.withProviderNames():
        Flow<PagingData<IpAddressEntry>> =
        combine(cachedIn(viewModelScope), providerNameMap) { history, providerNames ->
                history.map { it.toIpAddressEntry(providerNames[it.providerId]) }
            }
            .cachedIn(viewModelScope)

    private fun AddressHistory.toIpAddressEntry(providerName: String?): IpAddressEntry =
        IpAddressEntry(
            uniqueId = id.value.toString(),
            timestamp = timestamp.toLocalDateTime(TimeZone.currentSystemDefault()),
            address = address,
            transports = transports.prioritizePhysical(),
            provider = providerName,
        )
}

private fun Iterable<Transport>.prioritizePhysical() = sortedWith { transport, _ ->
    if (transport is Transport.Physical) 1 else 0
}
