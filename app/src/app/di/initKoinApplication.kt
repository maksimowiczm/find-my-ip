package com.maksimowiczm.findmyip.app.di

import com.maksimowiczm.findmyip.core.di.coreModule
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.koinApplication

fun initKoinApplication(config: KoinAppDeclaration? = null) = koinApplication {
    modules(appModule, coreModule)
    config?.invoke(this)
}
