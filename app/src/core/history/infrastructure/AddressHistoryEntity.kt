package com.maksimowiczm.findmyip.core.history.infrastructure

import androidx.room3.*
import com.maksimowiczm.core.room.RoomJson
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.Transport
import kotlin.uuid.Uuid

@Entity(tableName = "AddressHistory")
data class AddressHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val providerId: Uuid,
    val providerName: String,
    val timestampEpochMs: Long,
    val ipAddress: RoomJson<IpAddress>,
    val canonicalAddress: String,
    val transports: Set<Transport>,
)
