package com.maksimowiczm.findmyip.core.history.domain

sealed interface SearchHistoryCommand {
    data class RecordSearchQuery(val query: SearchQuery.NotBlank) : SearchHistoryCommand
}
