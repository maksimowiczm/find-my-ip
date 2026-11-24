package com.maksimowiczm.findmyip.features.home.integration

import androidx.room3.*
import com.maksimowiczm.core.room.RoomJson
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionType
import kotlin.uuid.Uuid

@Entity(tableName = "AddressHistory")
data class AddressHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val providerId: Uuid,
    val providerName: String,
    val timestampEpochMs: Long,
    val ipAddress: RoomJson<IpAddress>,
    val connectionType: ConnectionType,
)
