package com.maksimowiczm.findmyip.capabilities.monitoring

import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.connection.application.ConnectionRecordService
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordCommand
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordId
import com.maksimowiczm.findmyip.core.connection.domain.TransportsObserver
import com.maksimowiczm.findmyip.core.provider.application.ProviderService
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategyExecutor
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

class GetProviderIpAddressUseCase(
    private val connectionRecordService: ConnectionRecordService,
    private val providerService: ProviderService,
    private val transportsObserver: TransportsObserver,
    private val providerStrategyExecutor: ProviderStrategyExecutor,
    private val clock: Clock = Clock.System,
) {
    sealed interface Result {
        data object ProviderNotFound : Result

        data class ProviderStrategyError(val throwable: Throwable) : Result

        data class Success(
            val providerName: String,
            val timestamp: Instant,
            val ipAddress: IpAddress,
            val transports: Set<Transport>,
        ) : Result
    }

    suspend fun get(providerId: ProviderId): Result {
        val provider = providerService.observe(providerId).first() ?: return Result.ProviderNotFound

        val timestamp = clock.now()
        val transports = transportsObserver.observe().first()
        val ipAddress =
            try {
                providerStrategyExecutor.execute(provider.strategy)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                return Result.ProviderStrategyError(throwable = e)
            }

        val id = ConnectionRecordId()
        connectionRecordService.handle(
            id = id,
            command =
                ConnectionRecordCommand.Record(
                    id = id,
                    ipAddress = ipAddress,
                    transports = transports,
                    providerId = provider.id,
                    timestamp = timestamp,
                ),
        )

        return Result.Success(
            providerName = provider.name,
            timestamp = timestamp,
            ipAddress = ipAddress,
            transports = transports,
        )
    }
}
