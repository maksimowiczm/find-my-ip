package com.maksimowiczm.findmyip.core.connection.domain

import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.event.functional.Decider
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.Transport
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
    val transports: Set<Transport>,
    val providerId: ProviderId,
    val timestamp: Instant,
)

sealed interface ConnectionRecordCommand {
    data class Record(
        val id: ConnectionRecordId,
        val ipAddress: IpAddress,
        val transports: Set<Transport>,
        val providerId: ProviderId,
        val timestamp: Instant,
    ) : ConnectionRecordCommand

    data class ImportFindMyIp4(
        val id: ConnectionRecordId,
        val ipAddress: IpAddress,
        val transport: Transport,
        val providerId: ProviderId,
        val timestamp: Instant,
    ) : ConnectionRecordCommand

    data class ImportFindMyIp5(
        val id: ConnectionRecordId,
        val ipAddress: IpAddress,
        val transport: Transport,
        val providerId: ProviderId,
        val timestamp: Instant,
    ) : ConnectionRecordCommand
}

@Serializable sealed interface ConnectionRecordEvent : DomainEvent

@Serializable
data class ConnectionRecordedEvent(
    val id: ConnectionRecordId,
    val ipAddress: IpAddress,
    val transports: Set<Transport>,
    val providerId: ProviderId,
    val timestamp: Instant,
) : ConnectionRecordEvent

@Serializable
data class ConnectionRecordFindMyIp4ImportedEvent(
    val id: ConnectionRecordId,
    val ipAddress: IpAddress,
    val transport: Transport,
    val providerId: ProviderId,
    val timestamp: Instant,
) : ConnectionRecordEvent

@Serializable
data class ConnectionRecordFindMyIp5ImportedEvent(
    val id: ConnectionRecordId,
    val ipAddress: IpAddress,
    val transport: Transport,
    val providerId: ProviderId,
    val timestamp: Instant,
) : ConnectionRecordEvent

fun ConnectionRecord?.decide(command: ConnectionRecordCommand): List<ConnectionRecordEvent> =
    when (command) {
        is ConnectionRecordCommand.Record ->
            listOf(
                ConnectionRecordedEvent(
                    id = command.id,
                    ipAddress = command.ipAddress,
                    transports = command.transports,
                    providerId = command.providerId,
                    timestamp = command.timestamp,
                ),
            )

        is ConnectionRecordCommand.ImportFindMyIp4 ->
            listOf(
                ConnectionRecordFindMyIp4ImportedEvent(
                    id = command.id,
                    ipAddress = command.ipAddress,
                    transport = command.transport,
                    providerId = command.providerId,
                    timestamp = command.timestamp,
                ),
            )

        is ConnectionRecordCommand.ImportFindMyIp5 ->
            listOf(
                ConnectionRecordFindMyIp5ImportedEvent(
                    id = command.id,
                    ipAddress = command.ipAddress,
                    transport = command.transport,
                    providerId = command.providerId,
                    timestamp = command.timestamp,
                ),
            )
    }

@Suppress("UnusedReceiverParameter")
fun ConnectionRecord?.apply(event: ConnectionRecordEvent) =
    when (event) {
        is ConnectionRecordedEvent ->
            ConnectionRecord(
                id = event.id,
                ipAddress = event.ipAddress,
                transports = event.transports,
                providerId = event.providerId,
                timestamp = event.timestamp,
            )
        is ConnectionRecordFindMyIp4ImportedEvent ->
            ConnectionRecord(
                id = event.id,
                ipAddress = event.ipAddress,
                transports = setOf(event.transport),
                providerId = event.providerId,
                timestamp = event.timestamp,
            )
        is ConnectionRecordFindMyIp5ImportedEvent ->
            ConnectionRecord(
                id = event.id,
                ipAddress = event.ipAddress,
                transports = setOf(event.transport),
                providerId = event.providerId,
                timestamp = event.timestamp,
            )
    }

fun Iterable<ConnectionRecordEvent>.toConnectionRecord(): ConnectionRecord? =
    fold(null) { state, event -> state.apply(event) }

val connectionRecordDecider =
    Decider<ConnectionRecordCommand, ConnectionRecordEvent, ConnectionRecord?>(
        decide = { command, state -> state.decide(command) },
        evolve = { state, event -> state.apply(event) },
        initialState = null,
    )
