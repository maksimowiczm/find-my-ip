package com.maksimowiczm.findmyip.core.provider.domain

import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.event.functional.Decider
import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable

@Serializable @JvmInline value class ProviderId(val value: Uuid = Uuid.random())

@Serializable
data class Provider(
    val id: ProviderId,
    val name: String,
    val strategy: ProviderStrategy,
)

@Serializable
sealed interface ProviderStrategy {
    val url: String

    data class PlainText(override val url: String) : ProviderStrategy
}

sealed interface ProviderCommand

@Serializable sealed interface ProviderEvent : DomainEvent

fun Provider?.decide(command: ProviderCommand): List<ProviderEvent> = emptyList()

fun Provider?.apply(event: ProviderEvent): Provider? = this

fun Iterable<ProviderEvent>.toProvider(): Provider =
    Provider(
        id = ProviderId(),
        name = "ipfiy IPv4",
        strategy = ProviderStrategy.PlainText(url = "https://api.ipify.org"),
    )

val providerDecider =
    Decider<ProviderCommand, ProviderEvent, Provider?>(
        decide = { command, state -> state.decide(command) },
        evolve = { state, event -> state.apply(event) },
        initialState = null,
    )
