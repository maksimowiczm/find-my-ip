package com.maksimowiczm.findmyip.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionType
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionTypeObserver
import com.maksimowiczm.findmyip.core.provider.application.ProviderReadModel
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import com.maksimowiczm.findmyip.features.home.integration.AddressHistoryDao
import com.maksimowiczm.findmyip.features.home.integration.AddressHistoryEntity
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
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
    addressHistoryDao: AddressHistoryDao,
    connectionTypeObserver: ConnectionTypeObserver,
) : ViewModel() {
    private val isRefreshing = MutableStateFlow(false)
    private val current = MutableStateFlow<Map<ProviderId, IpAddressEntry>>(emptyMap())
    private val searchFilter =
        MutableStateFlow(SearchFilter(connectionTypes = emptySet(), dateRange = null))

    @OptIn(ExperimentalCoroutinesApi::class)
    private val filteredHistory: Flow<Pair<SearchFilter, List<AddressHistoryEntity>>> =
        searchFilter.flatMapLatest { filter ->
            val timeZone = TimeZone.currentSystemDefault()
            val range = filter.dateRange
            addressHistoryDao
                .observe(
                    connectionTypes =
                        filter.connectionTypes.ifEmpty { ConnectionType.entries.toSet() }.toList(),
                    startEpochMs = range?.start?.atStartOfDayIn(timeZone)?.toEpochMilliseconds(),
                    endExclusiveEpochMs =
                        range
                            ?.end
                            ?.plus(DatePeriod(days = 1))
                            ?.atStartOfDayIn(timeZone)
                            ?.toEpochMilliseconds(),
                )
                .map { history -> filter to history }
                .onStart { emit(filter to emptyList()) }
        }

    val uiState: StateFlow<HomeUiState> =
        combine(
                isRefreshing,
                current,
                filteredHistory,
            ) { isRefreshing, current, [searchFilter, history] ->
                val historyEntries = history.map { it.toIpAddressEntry() }

                HomeUiState(
                    current = current.values.toList(),
                    recent = historyEntries,
                    searchHistory = emptyList(),
                    isRefreshing = isRefreshing,
                    searchFilter = searchFilter,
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
                        isRefreshing = false,
                        searchFilter = SearchFilter(connectionTypes = emptySet(), dateRange = null),
                    ),
            )

    init {
        connectionTypeObserver.observe().onEach { refresh() }.launchIn(viewModelScope)
        providerReadModel.observeAll().onEach { refresh() }.launchIn(viewModelScope)
    }

    fun updateSearchFilter(searchFilter: SearchFilter) {
        this.searchFilter.update { searchFilter }
    }

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            val providers = providerReadModel.observeAll().first().filter { it.isActive }

            try {
                val jobs = providers.map { provider ->
                    async {
                        try {
                            withTimeout(5.seconds) {
                                delay(200.milliseconds)
                                when (val result = getProviderIpAddressUseCase.get(provider.id)) {
                                    GetProviderIpAddressUseCase.Result.ProviderNotFound -> null
                                    is GetProviderIpAddressUseCase.Result.ProviderStrategyError ->
                                        null
                                    is GetProviderIpAddressUseCase.Result.Success ->
                                        provider.id to
                                            IpAddressEntry(
                                                provider = result.providerName,
                                                timestamp =
                                                    result.timestamp.toLocalDateTime(
                                                        TimeZone.currentSystemDefault(),
                                                    ),
                                                address = result.ipAddress,
                                                connectionType = result.connectionType,
                                            )
                                }
                            }
                        } catch (_: TimeoutCancellationException) {
                            null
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

    private fun AddressHistoryEntity.toIpAddressEntry(): IpAddressEntry =
        IpAddressEntry(
            timestamp =
                Instant.fromEpochMilliseconds(timestampEpochMs)
                    .toLocalDateTime(
                        TimeZone.currentSystemDefault(),
                    ),
            address = ipAddress.value,
            connectionType = connectionType,
            provider = providerName,
        )
}
