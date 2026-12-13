package com.maksimowiczm.findmyip.core.connection

import com.maksimowiczm.findmyip.core.connection.infrastructure.PlatformTransportsObserver
import org.koin.core.definition.KoinDefinition
import org.koin.core.module.Module
import org.koin.plugin.module.dsl.single

internal actual fun Module.platformTransportsObserver():
    KoinDefinition<PlatformTransportsObserver> = single()
