package com.maksimowiczm.findmyip.core.domain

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
    data object PlainText : ProviderStrategy
}
