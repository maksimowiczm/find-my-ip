package com.maksimowiczm.findmyip.core.history.application

import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.event.EventHandler
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordedEvent
import com.maksimowiczm.findmyip.core.history.domain.AddressHistory
import com.maksimowiczm.findmyip.core.history.domain.HistoryRepository

class AddressHistorySynchronizer(val historyRepository: HistoryRepository) : EventHandler {
    override suspend fun handle(event: DomainEvent) {
        if (event !is ConnectionRecordedEvent) return

        historyRepository.withWriteTransaction {
            val latest = getLatest(event.providerId)
            if (latest?.address == event.ipAddress) {
                return@withWriteTransaction
            }

            insert(
                AddressHistory(
                    timestamp = event.timestamp,
                    address = event.ipAddress,
                    connectionType = event.connectionType,
                    providerId = event.providerId,
                ),
            )
        }
    }
}
