package com.maksimowiczm.findmyip.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionTypeObserver
import com.maksimowiczm.findmyip.core.provider.application.ProviderReadModel
import com.maksimowiczm.findmyip.features.home.integration.AddressHistoryDao
import com.maksimowiczm.findmyip.features.home.integration.AddressHistoryEntity
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

internal class HomeViewModel(
    private val providerReadModel: ProviderReadModel,
    private val getProviderIpAddressUseCase: GetProviderIpAddressUseCase,
    addressHistoryDao: AddressHistoryDao,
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
        addressHistoryDao
            .observeAll()
            .onEach { history ->
                val historyEntries = history.map { it.toIpAddressEntry() }

                uiState.update {
                    it.copy(
                        current = historyEntries.firstOrNull()?.let(::listOf).orEmpty(),
                        recent = historyEntries.drop(1),
                        searchHistory =
                            historyEntries.map { item -> item.address.toString() }.distinct(),
                    )
                }
            }
            .launchIn(viewModelScope)

        connectionTypeObserver.observe().onEach { refresh() }.launchIn(viewModelScope)
    }

    fun updateSearchFilter(searchFilter: SearchFilter) {
        uiState.update { it.copy(searchFilter = searchFilter) }
    }

    fun refresh() {
        viewModelScope.launch {
            uiState.update { it.copy(isRefreshing = true) }

            val providers = providerReadModel.observeAll().first().filter { it.isActive }

            val jobs = providers.map { provider ->
                async {
                    try {
                        withTimeout(5.seconds) {
                            delay(200.milliseconds)
                            getProviderIpAddressUseCase.get(provider.id)
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {}
                }
            }

            val _ = jobs.awaitAll()

            uiState.update { it.copy(isRefreshing = false) }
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
