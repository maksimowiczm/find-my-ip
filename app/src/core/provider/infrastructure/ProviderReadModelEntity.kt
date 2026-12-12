package com.maksimowiczm.findmyip.core.provider.infrastructure

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.maksimowiczm.core.room.RoomJson
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategy
import kotlin.uuid.Uuid

@Entity(tableName = "Provider")
data class ProviderReadModelEntity(
    @PrimaryKey val id: Uuid,
    val name: String,
    val strategy: RoomJson<ProviderStrategy>,
    val isActive: Boolean,
)
