package com.maksimowiczm.findmyip.features.provider.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksimowiczm.findmyip.core.common.domain.toJsonPath
import com.maksimowiczm.findmyip.core.provider.application.ProviderService
import com.maksimowiczm.findmyip.core.provider.domain.ProviderCommand
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategy
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

internal class AddProviderViewModel(
    private val providerService: ProviderService,
) : ViewModel() {
    val isLocked: StateFlow<Boolean>
        field = MutableStateFlow(false)

    private val _uiEventBus = Channel<ProviderAddedUiEvent>()
    val uiEvents = _uiEventBus.receiveAsFlow()

    fun createProvider(from: ProviderFormState) {
        require(from.isValid) { "Cannot create a provider from an invalid form" }

        if (!isLocked.compareAndSet(expect = false, update = true)) {
            return
        }

        viewModelScope.launch {
            val id = ProviderId()
            val strategy =
                when (from.strategy) {
                    ProviderFormState.Strategy.Text ->
                        ProviderStrategy.PlainText(from.url.textFieldState.text.toString())
                    ProviderFormState.Strategy.Json ->
                        ProviderStrategy.Json(
                            url = from.url.textFieldState.text.toString(),
                            jsonPath =
                                from.jqExpression.textFieldState.text.toString().toJsonPath(),
                        )
                }

            providerService.handle(
                id = id,
                command =
                    ProviderCommand.Create(
                        id = id,
                        name = from.name.textFieldState.text.toString(),
                        strategy = strategy,
                    ),
            )
            _uiEventBus.send(ProviderAddedUiEvent)
        }
    }
}
