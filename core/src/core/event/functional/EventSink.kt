package com.maksimowiczm.core.event.functional

import com.maksimowiczm.core.event.EventNotifier

fun interface EventSink<E> {
    suspend fun publish(stream: String, events: Iterable<E>)
}

/**
 * Combines this sink with [other], returning a sink that publishes to both.
 *
 * Both sinks receive every call to [EventSink.publish], in the order this sink then [other], for as
 * long as no sink throws first.
 */
operator fun <E> EventSink<E>.plus(other: EventSink<E>): EventSink<E> =
    EventSink { stream, events ->
        publish(stream, events)
        other.publish(stream, events)
    }

/**
 * Adapts [EventNotifier] into an [EventSink] by [notify]-ing each event, ignoring the stream id.
 *
 * Useful for feeding an [EventNotifier] into code that expects an [EventSink], e.g. composing it
 * alongside a persistence-backed sink. Since [EventNotifier] has no notion of streams, the `stream`
 * argument passed to the resulting [EventSink.publish] is discarded.
 */
fun EventNotifier.asEventSink() = EventSink { _, events -> notify(events) }
