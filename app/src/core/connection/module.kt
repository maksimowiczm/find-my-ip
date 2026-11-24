package com.maksimowiczm.findmyip.core.connection

import com.maksimowiczm.findmyip.core.connection.application.ConnectionRecordService
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionTypeObserver
import com.maksimowiczm.findmyip.core.connection.infrastrcture.PlatformConnectionTypeObserver
import org.koin.core.definition.KoinDefinition
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.plugin.module.dsl.factory

internal fun Module.connection() {
    factory<ConnectionRecordService>()
    platformConnectionTypeObserver().bind<ConnectionTypeObserver>()
}

internal expect fun Module.platformConnectionTypeObserver():
    KoinDefinition<PlatformConnectionTypeObserver>
