package com.maksimowiczm.core.event

interface EventHandler<E> {
    suspend fun handle(event: E)
}
