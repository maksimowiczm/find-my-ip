package com.maksimowiczm.findmyip.core.history.domain

import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionType
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlin.jvm.JvmInline
import kotlin.time.Instant
import kotlin.uuid.Uuid

@JvmInline value class AddressHistoryId(val uuid: Uuid = Uuid.random())

data class AddressHistory(
    val id: AddressHistoryId = AddressHistoryId(),
    val timestamp: Instant,
    val address: IpAddress,
    val connectionType: ConnectionType,
    val providerId: ProviderId,
)
