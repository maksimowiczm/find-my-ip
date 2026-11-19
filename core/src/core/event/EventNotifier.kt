package com.maksimowiczm.core.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch

/**
 * A live broadcast channel for [DomainEvent]s: publish an event, and any current subscriber can
 * observe it via [events] as it happens.
 */
interface EventNotifier {
    suspend fun notify(event: DomainEvent)

    suspend fun notify(events: Iterable<DomainEvent>)

    val events: Flow<DomainEvent>
}

inline fun <reified E> EventNotifier.subscribe(
    coroutineScope: CoroutineScope,
    handler: EventHandler<E>,
) = coroutineScope.launch { events.filterIsInstance<E>().collect(handler::handle) }
