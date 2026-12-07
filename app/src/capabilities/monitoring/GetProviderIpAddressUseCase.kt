package com.maksimowiczm.findmyip.capabilities.monitoring

import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.connection.application.ConnectionRecordService
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordCommand
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordId
import com.maksimowiczm.findmyip.core.connection.domain.TransportsObserver
import com.maksimowiczm.findmyip.core.provider.domain.Provider
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategyExecutor
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout

class GetProviderIpAddressUseCase(
    private val connectionRecordService: ConnectionRecordService,
    private val transportsObserver: TransportsObserver,
    private val providerStrategyExecutor: ProviderStrategyExecutor,
    private val clock: Clock = Clock.System,
) {
    sealed interface Result {
        val providerId: ProviderId
        val providerName: String

        data class Success(
            override val providerId: ProviderId,
            override val providerName: String,
            val timestamp: Instant,
            val ipAddress: IpAddress,
            val transports: Set<Transport>,
        ) : Result

        data class Error(
            override val providerId: ProviderId,
            override val providerName: String,
            val throwable: Throwable,
        ) : Result
    }

    suspend fun get(provider: Provider, timeout: Duration? = null): Result {
        val timestamp = clock.now()
        val transports = transportsObserver.observe().first()

        return try {
            val ipAddress =
                if (timeout != null)
                    withTimeout(timeout) { providerStrategyExecutor.execute(provider.strategy) }
                else providerStrategyExecutor.execute(provider.strategy)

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

            Result.Success(provider.id, provider.name, timestamp, ipAddress, transports)
        } catch (e: TimeoutCancellationException) {
            Result.Error(provider.id, provider.name, e) // our timeout, report it
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.Error(provider.id, provider.name, e)
        }
    }
}
