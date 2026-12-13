package com.maksimowiczm.findmyip.core.provider.domain

import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.event.functional.Decider
import com.maksimowiczm.findmyip.core.common.domain.JsonPath
import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable

@Serializable @JvmInline value class ProviderId(val value: Uuid = Uuid.random())

@Serializable
data class Provider(
    val id: ProviderId,
    val name: String,
    val strategy: ProviderStrategy,
    val isActive: Boolean,
)

@Serializable
sealed interface ProviderStrategy {
    val url: String

    @Serializable data class PlainText(override val url: String) : ProviderStrategy

    @Serializable
    data class Json(override val url: String, val jsonPath: JsonPath) : ProviderStrategy
}

sealed interface ProviderCommand {
    data class Seed(
        val id: ProviderId,
        val name: String,
        val strategy: ProviderStrategy,
    ) : ProviderCommand

    data class Create(
        val id: ProviderId,
        val name: String,
        val strategy: ProviderStrategy,
    ) : ProviderCommand

    data class Update(
        val name: String?,
        val strategy: ProviderStrategy?,
        val isActive: Boolean?,
    ) : ProviderCommand

    data object Delete : ProviderCommand
}

@Serializable sealed interface ProviderEvent : DomainEvent

@Serializable
data class ProviderSeededEvent(
    val id: ProviderId,
    val name: String,
    val strategy: ProviderStrategy,
    val isActive: Boolean,
) : ProviderEvent

@Serializable
data class ProviderCreatedEvent(
    val id: ProviderId,
    val name: String,
    val strategy: ProviderStrategy,
    val isActive: Boolean,
) : ProviderEvent

@Serializable
data class ProviderUpdatedEvent(
    val id: ProviderId,
    val name: String?,
    val strategy: ProviderStrategy?,
    val isActive: Boolean?,
) : ProviderEvent

@Serializable
data class ProviderDeleted(
    val id: ProviderId,
) : ProviderEvent

fun Provider?.decide(command: ProviderCommand): List<ProviderEvent> =
    when (command) {
        is ProviderCommand.Seed -> {
            require(this == null) { "Cannot seed a provider that already exists" }
            listOf(
                ProviderSeededEvent(
                    id = command.id,
                    name = command.name,
                    strategy = command.strategy,
                    isActive = true,
                ),
            )
        }

        is ProviderCommand.Create -> {
            require(this == null) { "Cannot create a provider that already exists" }
            listOf(
                ProviderCreatedEvent(
                    id = command.id,
                    name = command.name,
                    strategy = command.strategy,
                    isActive = true,
                ),
            )
        }

        is ProviderCommand.Update -> {
            requireNotNull(this) { "Cannot update a provider that does not exist" }

            if (command.name == null && command.strategy == null && command.isActive == null) {
                return emptyList()
            }

            listOf(
                ProviderUpdatedEvent(
                    id = this.id,
                    name = command.name,
                    strategy = command.strategy,
                    isActive = command.isActive,
                ),
            )
        }

        is ProviderCommand.Delete -> {
            requireNotNull(this) { "Cannot delete a provider that does not exist" }
            listOf(
                ProviderDeleted(
                    id = this.id,
                ),
            )
        }
    }

fun Provider?.apply(event: ProviderEvent): Provider? =
    when (event) {
        is ProviderSeededEvent ->
            Provider(
                id = event.id,
                name = event.name,
                strategy = event.strategy,
                isActive = event.isActive,
            )

        is ProviderCreatedEvent ->
            Provider(
                id = event.id,
                name = event.name,
                strategy = event.strategy,
                isActive = event.isActive,
            )

        is ProviderUpdatedEvent ->
            this?.copy(
                name = event.name ?: this.name,
                strategy = event.strategy ?: this.strategy,
                isActive = event.isActive ?: this.isActive,
            )

        is ProviderDeleted -> null
    }

fun Iterable<ProviderEvent>.toProvider(): Provider? =
    fold(null) { state, event -> state.apply(event) }

val providerDecider =
    Decider<ProviderCommand, ProviderEvent, Provider?>(
        decide = { command, state -> state.decide(command) },
        evolve = { state, event -> state.apply(event) },
        initialState = null,
    )
