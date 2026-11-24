package com.maksimowiczm.findmyip.features.home.integration

import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.event.EventHandler
import com.maksimowiczm.core.room.RoomJson.Companion.asRoomJson
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordEvent
import com.maksimowiczm.findmyip.core.provider.application.ProviderService
import kotlinx.coroutines.flow.first

class AddressHistorySynchronizer(
    val dao: AddressHistoryDao,
    val providerService: ProviderService,
) : EventHandler {
    override suspend fun handle(event: DomainEvent) =
        when (event) {
            is ConnectionRecordEvent.Recorded -> handle(event)
            else -> Unit
        }

    suspend fun handle(event: ConnectionRecordEvent.Recorded) {
        val provider = providerService.observe(event.providerId).first() ?: return

        val entity =
            AddressHistoryEntity(
                id = 0,
                providerId = event.providerId.value,
                providerName = provider.name,
                timestampEpochMs = event.timestamp.toEpochMilliseconds(),
                ipAddress = event.ipAddress.asRoomJson(),
                connectionType = event.connectionType,
            )

        dao.insert(entity)
    }
}
