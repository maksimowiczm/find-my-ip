package com.maksimowiczm.findmyip.core.application

import com.maksimowiczm.findmyip.core.domain.ConnectionRecord
import com.maksimowiczm.findmyip.core.domain.ConnectionRecordCommand
import com.maksimowiczm.findmyip.core.domain.ConnectionRecordId
import com.maksimowiczm.findmyip.core.domain.ConnectionTypeObserver
import com.maksimowiczm.findmyip.core.domain.ProviderId
import com.maksimowiczm.findmyip.core.domain.ProviderStrategyExecutor
import kotlin.time.Clock
import kotlinx.coroutines.flow.first

class GetProviderIpAddressUseCase(
    private val connectionRecordService: ConnectionRecordService,
    private val providerService: ProviderService,
    private val connectionTypeObserver: ConnectionTypeObserver,
    private val providerStrategyExecutor: ProviderStrategyExecutor,
    private val clock: Clock,
) {
    sealed interface Result {
        data object ProviderNotFound : Result

        data class Success(val record: ConnectionRecord) : Result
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
