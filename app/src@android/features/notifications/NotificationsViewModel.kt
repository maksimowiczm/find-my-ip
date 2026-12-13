package com.maksimowiczm.findmyip.features.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksimowiczm.core.preferences.UserPreferencesRepository
import com.maksimowiczm.core.preferences.observe
import com.maksimowiczm.core.preferences.update
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.notifications.domain.NotificationsPreferences
import com.maksimowiczm.findmyip.core.provider.application.ProviderReadModel
import com.maksimowiczm.findmyip.core.provider.domain.Provider
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class NotificationsViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val providerReadModel: ProviderReadModel,
) : ViewModel() {
    val uiState: StateFlow<NotificationUiState?> =
        combine(
                userPreferencesRepository.observe<NotificationsPreferences>(),
                providerReadModel.observeAll(),
                ::createUiState,
            )
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5.seconds),
                initialValue = null,
            )

    fun toggleNotifyOnIpChange(enabled: Boolean) {
        viewModelScope.launch {
            val allProviders = providerReadModel.observeAll().first().map(Provider::id)
            userPreferencesRepository.update<NotificationsPreferences> { current ->
                if (enabled) {
                    when (current) {
                        is NotificationsPreferences.Enabled -> current
                        NotificationsPreferences.Disabled ->
                            NotificationsPreferences.Enabled(
                                transports = Transport.all,
                                providers = allProviders,
                            )
                    }
                } else {
                    NotificationsPreferences.Disabled
                }
            }
        }
    }

    fun toggleTransport(transport: Transport, isEnabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateEnabledNotifications { current ->
                val newTransports =
                    if (isEnabled) (current.transports + transport)
                    else current.transports - transport

                current.copy(transports = newTransports.distinct())
            }
        }
    }

    fun toggleProvider(id: ProviderId, isEnabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.updateEnabledNotifications { current ->
                val newProviders =
                    if (isEnabled) (current.providers + id) else current.providers - id

                current.copy(providers = newProviders.distinct())
            }
        }
    }

    private fun createUiState(
        preferences: NotificationsPreferences,
        providers: List<Provider>,
    ): NotificationUiState =
        when (preferences) {
            NotificationsPreferences.Disabled ->
                NotificationUiState(
                    isNotifyOnIpChangeEnabled = false,
                    transportStates = emptyList(),
                    providerStates = emptyList(),
                )
            is NotificationsPreferences.Enabled ->
                NotificationUiState(
                    isNotifyOnIpChangeEnabled = true,
                    transportStates =
                        Transport.all.map { transport ->
                            TransportNotificationUiState(
                                transport = transport,
                                isEnabled = preferences.transports.contains(transport),
                            )
                        },
                    providerStates =
                        providers.map { (id, name) ->
                            ProviderNotificationUiState(
                                id = id,
                                name = name,
                                isEnabled = preferences.providers.contains(id),
                            )
                        },
                )
        }
}

private suspend fun UserPreferencesRepository.updateEnabledNotifications(
    block: (NotificationsPreferences.Enabled) -> (NotificationsPreferences.Enabled),
) =
    update<NotificationsPreferences> { current ->
        when (current) {
            NotificationsPreferences.Disabled -> current
            is NotificationsPreferences.Enabled -> block(current)
        }
    }
