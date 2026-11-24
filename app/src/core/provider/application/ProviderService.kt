package com.maksimowiczm.findmyip.core.provider.application

import com.maksimowiczm.core.event.EventNotifier
import com.maksimowiczm.core.event.functional.EventStore
import com.maksimowiczm.core.event.functional.asEventSink
import com.maksimowiczm.core.event.functional.asHandler
import com.maksimowiczm.core.event.functional.observe
import com.maksimowiczm.core.event.functional.plus
import com.maksimowiczm.findmyip.core.provider.domain.Provider
import com.maksimowiczm.findmyip.core.provider.domain.ProviderCommand
import com.maksimowiczm.findmyip.core.provider.domain.ProviderEvent
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import com.maksimowiczm.findmyip.core.provider.domain.providerDecider
import com.maksimowiczm.findmyip.core.provider.domain.toProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProviderService(
    private val eventStore: EventStore,
    eventNotifier: EventNotifier,
) {
    private fun stream(id: ProviderId): String = "Provider-${id.value}"

    private val commandHandler =
        providerDecider.asHandler(
            eventStore,
            eventStore + eventNotifier.asEventSink(),
        )

    suspend fun handle(id: ProviderId, command: ProviderCommand) {
        val _ = commandHandler(stream(id), command)
    }

    fun observe(id: ProviderId): Flow<Provider?> =
        eventStore.observe<ProviderEvent>(stream(id)).map { events ->
            events.toProvider()
        }
}
