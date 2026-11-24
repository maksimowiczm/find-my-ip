package com.maksimowiczm.findmyip.core.connection.domain

import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.event.functional.Decider
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlin.jvm.JvmInline
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable

@Serializable @JvmInline value class ConnectionRecordId(val value: Uuid = Uuid.random())

@Serializable
data class ConnectionRecord(
    val id: ConnectionRecordId = ConnectionRecordId(),
    val ipAddress: IpAddress,
    val connectionType: ConnectionType,
    val providerId: ProviderId,
    val timestamp: Instant,
)

sealed interface ConnectionRecordCommand {
    data class Record(
        val id: ConnectionRecordId,
        val ipAddress: IpAddress,
        val connectionType: ConnectionType,
        val providerId: ProviderId,
        val timestamp: Instant,
    ) : ConnectionRecordCommand
}

@Serializable
sealed interface ConnectionRecordEvent : DomainEvent {
    @Serializable
    data class Recorded(
        val id: ConnectionRecordId,
        val ipAddress: IpAddress,
        val connectionType: ConnectionType,
        val providerId: ProviderId,
        val timestamp: Instant,
    ) : ConnectionRecordEvent
}

fun ConnectionRecord?.decide(
    command: ConnectionRecordCommand,
): List<ConnectionRecordEvent> =
    when (command) {
        is ConnectionRecordCommand.Record ->
            listOf(
                ConnectionRecordEvent.Recorded(
                    id = command.id,
                    ipAddress = command.ipAddress,
                    connectionType = command.connectionType,
                    providerId = command.providerId,
                    timestamp = command.timestamp,
                ),
            )
    }

@Suppress("UnusedReceiverParameter")
fun ConnectionRecord?.apply(
    event: ConnectionRecordEvent,
) =
    when (event) {
        is ConnectionRecordEvent.Recorded ->
            ConnectionRecord(
                id = event.id,
                ipAddress = event.ipAddress,
                connectionType = event.connectionType,
                providerId = event.providerId,
                timestamp = event.timestamp,
            )
    }

fun Iterable<ConnectionRecordEvent>.toConnectionRecord(): ConnectionRecord? =
    fold(null) { state, event -> state.apply(event) }

val connectionRecordDecider =
    Decider<
        ConnectionRecordCommand,
        ConnectionRecordEvent,
        ConnectionRecord?,
    >(
        decide = { command, state -> state.decide(command) },
        evolve = { state, event -> state.apply(event) },
        initialState = null,
    )
