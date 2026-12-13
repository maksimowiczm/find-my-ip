package com.maksimowiczm.findmyip.core.connection

import com.maksimowiczm.findmyip.core.connection.application.ConnectionRecordService
import com.maksimowiczm.findmyip.core.connection.domain.TransportsObserver
import com.maksimowiczm.findmyip.core.connection.infrastructure.PlatformTransportsObserver
import org.koin.core.definition.KoinDefinition
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.plugin.module.dsl.factory

internal fun Module.connection() {
    factory<ConnectionRecordService>()
    platformTransportsObserver().bind<TransportsObserver>()
}

internal expect fun Module.platformTransportsObserver(): KoinDefinition<PlatformTransportsObserver>
