package com.maksimowiczm.findmyip.features.home

import com.maksimowiczm.findmyip.core.connection.application.ConnectionRecordService
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecord
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordCommand
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordId
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionTypeObserver
import com.maksimowiczm.findmyip.core.provider.application.ProviderService
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategyExecutor
import kotlin.time.Clock
import kotlinx.coroutines.flow.first

class GetProviderIpAddressUseCase(
    private val connectionRecordService: ConnectionRecordService,
    private val providerService: ProviderService,
    private val connectionTypeObserver: ConnectionTypeObserver,
    private val providerStrategyExecutor: ProviderStrategyExecutor,
    private val clock: Clock = Clock.System,
) {
    sealed interface Result {
        data object ProviderNotFound : Result

        data class Success(
            val record: ConnectionRecord,
        ) : Result
    }

    suspend fun get(providerId: ProviderId): Result {
        val provider = providerService.observe(providerId).first() ?: return Result.ProviderNotFound

        val timestamp = clock.now()
        val connectionType = connectionTypeObserver.observe().first()
        val ipAddress = providerStrategyExecutor.execute(provider.strategy)

        val id = ConnectionRecordId()
        connectionRecordService.handle(
            id = id,
            command =
                ConnectionRecordCommand.Record(
                    id = id,
                    ipAddress = ipAddress,
                    connectionType = connectionType,
                    providerId = provider.id,
                    timestamp = timestamp,
                ),
        )

        return Result.Success(
            ConnectionRecord(
                id = id,
                ipAddress = ipAddress,
                connectionType = connectionType,
                providerId = provider.id,
                timestamp = timestamp,
            ),
        )
    }
}
