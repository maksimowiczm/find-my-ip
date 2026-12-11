package com.maksimowiczm.findmyip.app

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksimowiczm.findmyip.core.provider.application.ProviderService
import com.maksimowiczm.findmyip.core.provider.domain.defaultProviders
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class AppViewModel(
    private val dataStore: DataStore<Preferences>,
    private val providerService: ProviderService,
) : ViewModel() {
    val status: StateFlow<AppStatus> =
        dataStore.data
            .map {
                if (it[onboardingCompletedKey] == true) AppStatus.Main else AppStatus.Onboarding
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5.seconds),
                initialValue = AppStatus.Splash,
            )

    fun completeOnboarding() {
        viewModelScope.launch {
            defaultProviders.forEach { provider ->
                providerService.handle(provider.id, provider)
            }
            dataStore.edit {
                it[onboardingCompletedKey] = true
            }
        }
    }
}

private val onboardingCompletedKey = booleanPreferencesKey("onboarding_completed")
