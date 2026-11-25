package com.maksimowiczm.core.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.Flow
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

context(scope: CoroutineScope)
fun EventNotifier.subscribe(handler: EventHandler) =
    scope.launch(start = CoroutineStart.UNDISPATCHED) { events.collect(handler::handle) }

context(scope: CoroutineScope)
fun EventNotifier.subscribe(handlers: Iterable<EventHandler>) =
    scope.launch(start = CoroutineStart.UNDISPATCHED) {
        handlers.forEach { handler -> subscribe(handler) }
    }
