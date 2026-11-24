package com.maksimowiczm.findmyip.app

import android.app.Application
import com.maksimowiczm.core.event.di.startEventHandlers
import com.maksimowiczm.findmyip.app.koin.initKoinApplication
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class FindMyIpApplication : Application() {
    private val coroutineScope =
        CoroutineScope(
            Dispatchers.Default + SupervisorJob() + CoroutineName(this::class.simpleName!!),
        )

    override fun onCreate() {
        super.onCreate()

        val koinApplication = initKoinApplication { androidContext(this@FindMyIpApplication) }
        startKoin(koinApplication)

        context(coroutineScope) { koinApplication.startEventHandlers() }
    }
}
