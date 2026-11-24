package com.maksimowiczm.findmyip.features.home.integration

import androidx.room3.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AddressHistoryDao {
    @Query(
        """
        SELECT *
        FROM AddressHistory
        ORDER BY timestampEpochMs DESC, id DESC
        """,
    )
    fun observeAll(): Flow<List<AddressHistoryEntity>>

    @Insert suspend fun insert(entity: AddressHistoryEntity)
}
