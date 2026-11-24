package com.maksimowiczm.findmyip.core.di

import com.maksimowiczm.findmyip.core.infrastructure.PlatformConnectionTypeObserver
import org.koin.core.definition.KoinDefinition
import org.koin.core.module.Module
import org.koin.plugin.module.dsl.single

internal actual fun Module.platformConnectionTypeObserver():
    KoinDefinition<PlatformConnectionTypeObserver> = single()
