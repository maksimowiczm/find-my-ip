package com.maksimowiczm.findmyip.core.history

import com.maksimowiczm.core.event.EventHandler
import com.maksimowiczm.findmyip.core.history.application.AddressHistorySynchronizer
import com.maksimowiczm.findmyip.core.history.application.SearchHistoryService
import com.maksimowiczm.findmyip.core.history.domain.HistoryRepository
import com.maksimowiczm.findmyip.core.history.domain.SearchQueryParser
import com.maksimowiczm.findmyip.core.history.infrastrcture.RoomHistoryRepository
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.single

internal fun Module.history() {
    single<HistoryRepository> { RoomHistoryRepository(get()) }
    single<AddressHistorySynchronizer>().bind<EventHandler>()
    factory<SearchQueryParser>()
    factory<SearchHistoryService>()
}
