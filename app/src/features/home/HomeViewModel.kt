package com.maksimowiczm.findmyip.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.connection.domain.TransportsObserver
import com.maksimowiczm.findmyip.core.history.application.SearchHistoryService
import com.maksimowiczm.findmyip.core.history.domain.AddressHistory
import com.maksimowiczm.findmyip.core.history.domain.HistoryRepository
import com.maksimowiczm.findmyip.core.history.domain.SearchHistory
import com.maksimowiczm.findmyip.core.history.domain.SearchHistoryCommand
import com.maksimowiczm.findmyip.core.history.domain.SearchQuery
import com.maksimowiczm.findmyip.core.history.domain.SearchQueryParser
import com.maksimowiczm.findmyip.core.provider.application.ProviderReadModel
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

internal class HomeViewModel(
    private val providerReadModel: ProviderReadModel,
    private val getProviderIpAddressUseCase: GetProviderIpAddressUseCase,
    historyRepository: HistoryRepository,
    transportsObserver: TransportsObserver,
    private val searchQueryParser: SearchQueryParser,
    private val searchHistoryService: SearchHistoryService,
) : ViewModel() {
    private companion object {
        private val TIMEOUT: Duration = 60.seconds
    }

    private val isRefreshing = MutableStateFlow(false)
    private val current = MutableStateFlow<Map<ProviderId, CurrentIpAddressEntry>>(emptyMap())
    private val searchFilter = MutableStateFlow(SearchFilter())
    private val searchQuery = MutableStateFlow<SearchQuery>(SearchQuery.Blank)
    private val recentHistory = historyRepository.observeRecent(limitPerProvider = 3)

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
            .cachedIn(viewModelScope)

    private val providerNameMap: Flow<Map<ProviderId, String>> =
        providerReadModel.observeAll().map { providers ->
            providers.associate { it.id to it.name }
        }

    val searchResults: Flow<PagingData<IpAddressEntry>> =
        combine(filteredHistory, providerNameMap) { history, providerNames ->
                history.map { it.toIpAddressEntry(providerNames[it.providerId]) }
            }
            .cachedIn(viewModelScope)

    val uiState: StateFlow<HomeUiState> =
        combine(
                isRefreshing,
                current,
                recentHistory,
                combine(searchFilter, searchQuery) { filter, query -> filter to query },
                providerNameMap,
                searchHistoryService.observe(),
            ) { args ->
                val isRefreshing = args[0] as Boolean
                val current = args[1] as Map<ProviderId, CurrentIpAddressEntry>
                val recent = args[2] as List<AddressHistory>
                val [filter, query] = args[3] as Pair<SearchFilter, SearchQuery>
                val providerNames = args[4] as Map<ProviderId, String>
                val searchHistory = args[5] as SearchHistory

                HomeUiState(
                    current = current.values.toList(),
                    recent = recent.map { it.toIpAddressEntry(providerNames[it.providerId]) },
                    searchHistory = searchHistory.history.map { it.query },
                    providers = providerNames.map { [id, name] -> ProviderOption(id, name) },
                    isRefreshing = isRefreshing,
                    searchFilter = filter,
                    isSearchActive =
                        query != SearchQuery.Blank ||
                            filter.transportsAny.isNotEmpty() ||
                            filter.transportsAll.isNotEmpty() ||
                            filter.providerIds.isNotEmpty() ||
                            filter.dateRange != null,
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5.seconds),
                initialValue =
                    HomeUiState(
                        current = emptyList(),
                        recent = emptyList(),
                        searchHistory = emptyList(),
                        providers = emptyList(),
                        isRefreshing = false,
                        searchFilter = SearchFilter(),
                        isSearchActive = false,
                    ),
            )

    init {
        transportsObserver.observe().onEach { refresh() }.launchIn(viewModelScope)
        providerReadModel.observeAll().onEach { refresh() }.launchIn(viewModelScope)
        searchQuery
            .filterIsInstance<SearchQuery.NotBlank>()
            .onEach { query ->
                searchHistoryService.handle(SearchHistoryCommand.RecordSearchQuery(query))
            }
            .launchIn(viewModelScope)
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
            val providers = providerReadModel.observeAll().first().filter { it.isActive }

            try {
                val jobs = providers.map { provider ->
                    async {
                        try {
                            withTimeout(TIMEOUT) {
                                delay(200.milliseconds)
                                when (val result = getProviderIpAddressUseCase.get(provider.id)) {
                                    GetProviderIpAddressUseCase.Result.ProviderNotFound -> null
                                    is GetProviderIpAddressUseCase.Result.ProviderStrategyError ->
                                        provider.id to
                                            CurrentIpAddressEntry.Error(
                                                uniqueId = provider.id.value.toString(),
                                                provider = provider.name,
                                                stackTrace = result.throwable.stackTraceToString(),
                                            )

                                    is GetProviderIpAddressUseCase.Result.Success ->
                                        provider.id to
                                            CurrentIpAddressEntry.Success(
                                                uniqueId = provider.id.value.toString(),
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
                        } catch (e: TimeoutCancellationException) {
                            provider.id to
                                CurrentIpAddressEntry.Error(
                                    uniqueId = provider.id.value.toString(),
                                    provider = provider.name,
                                    stackTrace = e.stackTraceToString(),
                                )
                        } catch (e: Throwable) {
                            if (e is CancellationException) throw e
                            provider.id to
                                CurrentIpAddressEntry.Error(
                                    uniqueId = provider.id.value.toString(),
                                    provider = provider.name,
                                    stackTrace = e.stackTraceToString(),
                                )
                        }
                    }
                }
                val results = jobs.awaitAll()
                current.value = results.filterNotNull().toMap()
            } finally {
                isRefreshing.value = false
            }
        }
    }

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
