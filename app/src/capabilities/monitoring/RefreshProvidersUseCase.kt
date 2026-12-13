package com.maksimowiczm.findmyip.capabilities.monitoring

import com.maksimowiczm.findmyip.core.provider.application.ProviderReadModel
import kotlin.time.Duration
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first

class RefreshProvidersUseCase(
    private val providerReadModel: ProviderReadModel,
    private val getProviderIpAddress: GetProviderIpAddressUseCase,
) {
    suspend fun refresh(timeout: Duration? = null): List<GetProviderIpAddressUseCase.Result> {
        val providers = providerReadModel.observeAll().first().filter { it.isActive }

        return coroutineScope {
            providers.map { async { getProviderIpAddress.get(it, timeout) } }.awaitAll()
        }
    }
}
