package com.maksimowiczm.core.event.functional

import com.maksimowiczm.core.event.DomainEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class NoopEventStore : EventStore {
    override suspend fun load(stream: String): Iterable<DomainEvent> = emptyList()

    override fun observe(stream: String): Flow<Iterable<DomainEvent>> = flowOf(emptyList())

    override suspend fun publish(stream: String, events: Iterable<DomainEvent>) = Unit
}
