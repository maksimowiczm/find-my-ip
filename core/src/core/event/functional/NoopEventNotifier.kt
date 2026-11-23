package com.maksimowiczm.core.event.functional

import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.event.EventNotifier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class NoopEventNotifier : EventNotifier {
    override suspend fun notify(event: DomainEvent) = Unit

    override suspend fun notify(events: Iterable<DomainEvent>) = Unit

    override val events: Flow<DomainEvent> = emptyFlow()
}
