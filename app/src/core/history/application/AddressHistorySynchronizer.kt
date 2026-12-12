package com.maksimowiczm.findmyip.core.history.application

import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.event.EventHandler
import com.maksimowiczm.core.event.EventNotifier
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordFindMyIp4ImportedEvent
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordFindMyIp5ImportedEvent
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordedEvent
import com.maksimowiczm.findmyip.core.history.domain.AddressHistory
import com.maksimowiczm.findmyip.core.history.domain.AddressHistoryId
import com.maksimowiczm.findmyip.core.history.domain.HistoryRepository
import com.maksimowiczm.findmyip.core.history.domain.ProviderAddressChangedEvent
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlin.time.Instant

class AddressHistorySynchronizer(
    val historyRepository: HistoryRepository,
    val eventNotifier: EventNotifier,
) : EventHandler {
    override suspend fun handle(event: DomainEvent) {
        when (event) {
            is ConnectionRecordedEvent -> handle(event)
            is ConnectionRecordFindMyIp4ImportedEvent -> handle(event)
            is ConnectionRecordFindMyIp5ImportedEvent -> handle(event)
        }
    }

    suspend fun handle(event: ConnectionRecordedEvent) {
        val addressHistoryId =
            recordAddress(
                providerId = event.providerId,
                ipAddress = event.ipAddress,
                transports = event.transports,
                timestamp = event.timestamp,
            )

        addressHistoryId?.let {
            eventNotifier.notify(
                ProviderAddressChangedEvent(
                    addressHistoryId = it,
                    timestamp = event.timestamp,
                    address = event.ipAddress,
                    providerId = event.providerId,
                    transports = event.transports,
                ),
            )
        }
    }

    suspend fun handle(event: ConnectionRecordFindMyIp4ImportedEvent) {
        recordAddress(
            providerId = event.providerId,
            ipAddress = event.ipAddress,
            transports = setOf(event.transport),
            timestamp = event.timestamp,
        )
    }

    suspend fun handle(event: ConnectionRecordFindMyIp5ImportedEvent) {
        recordAddress(
            providerId = event.providerId,
            ipAddress = event.ipAddress,
            transports = setOf(event.transport),
            timestamp = event.timestamp,
        )
    }

    private suspend fun recordAddress(
        providerId: ProviderId,
        ipAddress: IpAddress,
        transports: Set<Transport>,
        timestamp: Instant,
    ): AddressHistoryId? = historyRepository.withWriteTransaction {
        val latest = getLatest(providerId)
        if (latest?.address == ipAddress) {
            return@withWriteTransaction null
        }

        insert(
            AddressHistory(
                timestamp = timestamp,
                address = ipAddress,
                transports = transports,
                providerId = providerId,
            ),
        )
    }
}
