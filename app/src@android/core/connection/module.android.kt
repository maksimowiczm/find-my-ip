package com.maksimowiczm.findmyip.core.connection

import com.maksimowiczm.findmyip.core.connection.infrastrcture.PlatformConnectionTypeObserver
import org.koin.core.definition.KoinDefinition
import org.koin.core.module.Module
import org.koin.plugin.module.dsl.single

internal actual fun Module.platformConnectionTypeObserver():
    KoinDefinition<PlatformConnectionTypeObserver> = single()
