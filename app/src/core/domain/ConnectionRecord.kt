package com.maksimowiczm.findmyip.core.domain

import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable

@Serializable @JvmInline value class ConnectionRecordId(val value: Uuid = Uuid.random())

@Serializable
data class ConnectionRecord(
    val id: ConnectionRecordId = ConnectionRecordId(),
    val ipAddress: IpAddress,
    val connectionType: ConnectionType,
    val providerId: ProviderId,
)
