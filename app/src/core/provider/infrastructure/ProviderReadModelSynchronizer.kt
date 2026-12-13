package com.maksimowiczm.findmyip.core.provider.infrastructure

import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.event.EventHandler
import com.maksimowiczm.core.room.RoomJson.Companion.asRoomJson
import com.maksimowiczm.findmyip.core.provider.application.ProviderReadModel
import com.maksimowiczm.findmyip.core.provider.domain.Provider
import com.maksimowiczm.findmyip.core.provider.domain.ProviderCreatedEvent
import com.maksimowiczm.findmyip.core.provider.domain.ProviderDeleted
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import com.maksimowiczm.findmyip.core.provider.domain.ProviderSeededEvent
import com.maksimowiczm.findmyip.core.provider.domain.ProviderUpdatedEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class ProviderReadModelSynchronizer(
    private val dao: ProviderReadModelDao,
) : EventHandler, ProviderReadModel {
    override fun observeAll(): Flow<List<Provider>> =
        dao.observeAll().map { providers -> providers.map { it.toProvider() } }

    override suspend fun handle(event: DomainEvent) {
        when (event) {
            is ProviderSeededEvent ->
                dao.upsert(
                    ProviderReadModelEntity(
                        id = event.id.value,
                        name = event.name,
                        strategy = event.strategy.asRoomJson(),
                        isActive = event.isActive,
                    ),
                )
            is ProviderCreatedEvent ->
                dao.upsert(
                    ProviderReadModelEntity(
                        id = event.id.value,
                        name = event.name,
                        strategy = event.strategy.asRoomJson(),
                        isActive = event.isActive,
                    ),
                )
            is ProviderUpdatedEvent ->
                dao.update(
                    id = event.id.value,
                    name = event.name,
                    strategy = event.strategy?.asRoomJson(),
                    isActive = event.isActive,
                )
            is ProviderDeleted -> dao.delete(event.id.value)
            else -> Unit
        }
    }

    private fun ProviderReadModelEntity.toProvider() =
        Provider(
            id = ProviderId(id),
            name = name,
            strategy = strategy.value,
            isActive = isActive,
        )
}
