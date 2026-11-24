package com.maksimowiczm.core.event

interface EventHandler {
    suspend fun handle(event: DomainEvent)
}
