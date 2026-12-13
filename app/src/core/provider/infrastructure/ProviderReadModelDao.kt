package com.maksimowiczm.findmyip.core.provider.infrastructure

import androidx.room3.*
import com.maksimowiczm.core.room.RoomJson
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategy
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ProviderReadModelDao {
    @Query("SELECT * FROM Provider ORDER BY name, id")
    abstract fun observeAll(): Flow<List<ProviderReadModelEntity>>

    @Query("SELECT * FROM Provider WHERE id = :id")
    protected abstract suspend fun get(id: Uuid): ProviderReadModelEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsert(entity: ProviderReadModelEntity)

    @Transaction
    open suspend fun update(
        id: Uuid,
        name: String?,
        strategy: RoomJson<ProviderStrategy>?,
        isActive: Boolean?,
    ) {
        val entity = get(id) ?: return
        upsert(
            entity.copy(
                name = name ?: entity.name,
                strategy = strategy ?: entity.strategy,
                isActive = isActive ?: entity.isActive,
            ),
        )
    }

    @Query("DELETE FROM Provider WHERE id = :id") abstract suspend fun delete(id: Uuid)
}
