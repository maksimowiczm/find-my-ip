@file:MustUseReturnValues

package com.maksimowiczm.findmyip.core.history.domain

import com.maksimowiczm.core.event.functional.Decider
import com.maksimowiczm.findmyip.core.history.domain.SearchHistory.Companion.MAX_HISTORY_SIZE

data class SearchHistory(val history: List<SearchQuery.NotBlank> = emptyList()) {
    companion object {
        const val MAX_HISTORY_SIZE = 20
    }
}

fun SearchHistory.decide(command: SearchHistoryCommand): List<SearchHistoryEvent> =
    when (command) {
        is SearchHistoryCommand.RecordSearchQuery ->
            buildList {
                if (history.firstOrNull() != command.query) {
                    add(SearchQueryRecordedEvent(command.query))
                }
            }
    }

/** Applies a [SearchHistoryEvent] and returns a new immutable [SearchHistory] instance. */
fun SearchHistory.apply(event: SearchHistoryEvent): SearchHistory =
    when (event) {
        is SearchQueryRecordedEvent -> {
            val newHistory = listOf(event.query) + history.filterNot { it == event.query }
            copy(history = newHistory.take(MAX_HISTORY_SIZE))
        }
    }

fun Iterable<SearchHistoryEvent>.toSearchHistory(): SearchHistory =
    fold(SearchHistory()) { state, event -> state.apply(event) }

val searchHistoryDecider =
    Decider<SearchHistoryCommand, SearchHistoryEvent, SearchHistory>(
        decide = { command, state -> state.decide(command) },
        evolve = { state, event -> state.apply(event) },
        initialState = SearchHistory(),
    )
