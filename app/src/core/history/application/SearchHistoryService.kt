package com.maksimowiczm.findmyip.core.history.application

import com.maksimowiczm.core.event.EventNotifier
import com.maksimowiczm.core.event.functional.EventStore
import com.maksimowiczm.core.event.functional.asEventSink
import com.maksimowiczm.core.event.functional.asHandler
import com.maksimowiczm.core.event.functional.observe
import com.maksimowiczm.core.event.functional.plus
import com.maksimowiczm.findmyip.core.history.domain.SearchHistory
import com.maksimowiczm.findmyip.core.history.domain.SearchHistoryCommand
import com.maksimowiczm.findmyip.core.history.domain.SearchHistoryEvent
import com.maksimowiczm.findmyip.core.history.domain.searchHistoryDecider
import com.maksimowiczm.findmyip.core.history.domain.toSearchHistory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SearchHistoryService(
    private val eventStore: EventStore,
    eventNotifier: EventNotifier,
) {
    private val commandHandler =
        searchHistoryDecider.asHandler(
            eventStore,
            eventStore + eventNotifier.asEventSink(),
        )

    private companion object {
        const val STREAM = "SearchHistory"
    }

    suspend fun handle(command: SearchHistoryCommand) {
        val _ = commandHandler(STREAM, command)
    }

    fun observe(): Flow<SearchHistory> =
        eventStore.observe<SearchHistoryEvent>(STREAM).map { events ->
            events.toSearchHistory()
        }
}
