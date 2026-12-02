package com.maksimowiczm.findmyip.features.provider.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksimowiczm.findmyip.core.provider.application.ProviderReadModel
import com.maksimowiczm.findmyip.core.provider.application.ProviderService
import com.maksimowiczm.findmyip.core.provider.domain.ProviderCommand
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class ProviderListViewModel(
    providerReadModel: ProviderReadModel,
    private val providerService: ProviderService,
) : ViewModel() {
    val uiState: StateFlow<List<ProviderItemUiState>> =
        providerReadModel
            .observeAll()
            .map {
                it.map { provider ->
                    ProviderItemUiState(
                        id = provider.id,
                        title = provider.name,
                        url = provider.strategy.url,
                        isActive = provider.isActive,
                    )
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5.seconds),
                initialValue = emptyList(),
            )

    fun toggleProvider(id: ProviderId, newState: Boolean) {
        viewModelScope.launch {
            providerService.handle(
                id,
                ProviderCommand.Update(
                    name = null,
                    strategy = null,
                    isActive = newState,
                ),
            )
        }
    }

    fun deleteProvider(id: ProviderId) {
        viewModelScope.launch {
            providerService.handle(
                id = id,
                command = ProviderCommand.Delete,
            )
        }
    }
}
