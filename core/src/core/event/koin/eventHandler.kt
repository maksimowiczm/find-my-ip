package com.maksimowiczm.core.event.koin

import com.maksimowiczm.core.event.EventNotifier
import com.maksimowiczm.core.event.subscribe
import kotlinx.coroutines.CoroutineScope
import org.koin.core.KoinApplication

context(scope: CoroutineScope)
fun KoinApplication.startEventHandlers() = koin.get<EventNotifier>().subscribe(koin.getAll())
