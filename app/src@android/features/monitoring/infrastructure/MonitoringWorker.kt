package com.maksimowiczm.findmyip.features.monitoring.infrastructure

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.maksimowiczm.findmyip.capabilities.monitoring.GetProviderIpAddressUseCase
import com.maksimowiczm.findmyip.core.provider.application.ProviderReadModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first

class MonitoringWorker(
    context: Context,
    parameters: WorkerParameters,
    private val providerReadModel: ProviderReadModel,
    private val getProviderIpAddressUseCase: GetProviderIpAddressUseCase,
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result = coroutineScope {
        val providers = providerReadModel.observeAll().first().filter { it.isActive }

        providers.map { provider ->
            async {
                when (getProviderIpAddressUseCase.get(provider.id)) {
                    GetProviderIpAddressUseCase.Result.ProviderNotFound,
                    is GetProviderIpAddressUseCase.Result.ProviderStrategyError -> false
                    is GetProviderIpAddressUseCase.Result.Success -> true
                }
            }
        }.awaitAll()

        Result.success()
    }
}
