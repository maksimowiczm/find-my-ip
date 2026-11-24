package com.maksimowiczm.findmyip.core.connection.application

import com.maksimowiczm.core.event.EventNotifier
import com.maksimowiczm.core.event.functional.EventStore
import com.maksimowiczm.core.event.functional.asEventSink
import com.maksimowiczm.core.event.functional.asHandler
import com.maksimowiczm.core.event.functional.observe
import com.maksimowiczm.core.event.functional.plus
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecord
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordCommand
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordEvent
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordId
import com.maksimowiczm.findmyip.core.connection.domain.connectionRecordDecider
import com.maksimowiczm.findmyip.core.connection.domain.toConnectionRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ConnectionRecordService(
    private val eventStore: EventStore,
    eventNotifier: EventNotifier,
) {
    private fun stream(id: ConnectionRecordId): String = "ConnectionRecord-${id.value}"

    private val commandHandler =
        connectionRecordDecider.asHandler(
            eventStore,
            eventStore + eventNotifier.asEventSink(),
        )

    suspend fun handle(id: ConnectionRecordId, command: ConnectionRecordCommand) =
        commandHandler(stream(id), command)

    fun observe(id: ConnectionRecordId): Flow<ConnectionRecord?> =
        eventStore.observe<ConnectionRecordEvent>(stream(id)).map { events ->
            events.toConnectionRecord()
        }
}
