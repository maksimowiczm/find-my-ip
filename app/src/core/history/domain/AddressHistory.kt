package com.maksimowiczm.findmyip.core.history.domain

import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlin.jvm.JvmInline
import kotlin.time.Instant
import kotlinx.serialization.Serializable

@Serializable @JvmInline value class AddressHistoryId(val value: Long = 0)

data class AddressHistory(
    val id: AddressHistoryId = AddressHistoryId(),
    val timestamp: Instant,
    val address: IpAddress,
    val transports: Set<Transport>,
    val providerId: ProviderId,
)

@Serializable sealed interface AddressHistoryEvent : DomainEvent

/**
 * Emitted when a provider's current IP address differs from its previous address in history.
 * Contains the details of the newly recorded address.
 */
@Serializable
data class ProviderAddressChangedEvent(
    val addressHistoryId: AddressHistoryId,
    val timestamp: Instant,
    val address: IpAddress,
    val providerId: ProviderId,
    val transports: Set<Transport>,
) : AddressHistoryEvent
