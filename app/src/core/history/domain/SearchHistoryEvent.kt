package com.maksimowiczm.findmyip.core.history.domain

import com.maksimowiczm.core.event.DomainEvent
import kotlinx.serialization.Serializable

@Serializable sealed interface SearchHistoryEvent : DomainEvent

@Serializable
data class SearchQueryRecordedEvent(val query: SearchQuery.NotBlank) : SearchHistoryEvent
