package com.maksimowiczm.findmyip.core.analytics.application

import com.maksimowiczm.core.event.EventNotifier
import com.maksimowiczm.core.event.functional.EventStore
import com.maksimowiczm.core.event.functional.asEventSink
import com.maksimowiczm.core.event.functional.asHandler
import com.maksimowiczm.core.event.functional.observe
import com.maksimowiczm.core.event.functional.plus
import com.maksimowiczm.findmyip.core.analytics.domain.Analytics
import com.maksimowiczm.findmyip.core.analytics.domain.AnalyticsCommand
import com.maksimowiczm.findmyip.core.analytics.domain.AnalyticsEvent
import com.maksimowiczm.findmyip.core.analytics.domain.analyticsDecider
import com.maksimowiczm.findmyip.core.analytics.domain.toAnalytics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AnalyticsService(
    private val eventStore: EventStore,
    eventNotifier: EventNotifier,
) {
    private val commandHandler =
        analyticsDecider.asHandler(
            eventStore,
            eventStore + eventNotifier.asEventSink(),
        )

    suspend fun handle(command: AnalyticsCommand) {
        val _ = commandHandler(STREAM, command)
    }

    fun observe(): Flow<Analytics?> =
        eventStore.observe<AnalyticsEvent>(STREAM).map { events ->
            if (events.none()) null else events.toAnalytics()
        }

    private companion object {
        private const val STREAM = "Analytics"
    }
}
