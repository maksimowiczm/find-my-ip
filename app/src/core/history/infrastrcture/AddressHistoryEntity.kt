package com.maksimowiczm.findmyip.core.history.infrastrcture

import androidx.room3.*
import com.maksimowiczm.core.room.RoomJson
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionType
import kotlin.uuid.Uuid

@Entity(tableName = "AddressHistory")
data class AddressHistoryEntity(
    @PrimaryKey(autoGenerate = true) val sqliteId: Long = 0,
    val uuid: Uuid,
    val providerId: Uuid,
    val providerName: String,
    val timestampEpochMs: Long,
    val ipAddress: RoomJson<IpAddress>,
    val canonicalAddress: String,
    val connectionType: ConnectionType,
)
