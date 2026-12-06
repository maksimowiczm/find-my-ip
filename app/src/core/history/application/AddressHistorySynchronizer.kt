package com.maksimowiczm.findmyip.core.history.application

import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.event.EventHandler
import com.maksimowiczm.core.event.EventNotifier
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordedEvent
import com.maksimowiczm.findmyip.core.history.domain.AddressHistory
import com.maksimowiczm.findmyip.core.history.domain.HistoryRepository
import com.maksimowiczm.findmyip.core.history.domain.ProviderAddressChanged

class AddressHistorySynchronizer(
    val historyRepository: HistoryRepository,
    val eventNotifier: EventNotifier,
) : EventHandler {
    override suspend fun handle(event: DomainEvent) {
        if (event !is ConnectionRecordedEvent) return

        val addressHistoryId = historyRepository.withWriteTransaction {
            val latest = getLatest(event.providerId)
            if (latest?.address == event.ipAddress) {
                return@withWriteTransaction null
            }

            insert(
                AddressHistory(
                    timestamp = event.timestamp,
                    address = event.ipAddress,
                    transports = event.transports,
                    providerId = event.providerId,
                ),
            )
        }

        if (addressHistoryId != null) {
            eventNotifier.notify(
                ProviderAddressChanged(
                    addressHistoryId = addressHistoryId,
                    timestamp = event.timestamp,
                    address = event.ipAddress,
                    providerId = event.providerId,
                    transports = event.transports,
                ),
            )
        }
    }
}
