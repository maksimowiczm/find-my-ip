package com.maksimowiczm.findmyip.app

import android.app.Application
import com.maksimowiczm.core.event.koin.startEventHandlers
import com.maksimowiczm.findmyip.app.koin.appModule
import com.maksimowiczm.findmyip.app.koin.recordAppLaunch
import com.maksimowiczm.findmyip.capabilities.capabilitiesModule
import com.maksimowiczm.findmyip.core.coreModule
import com.maksimowiczm.findmyip.features.featuresModule
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.koinApplication

class FindMyIpApplication : Application() {
    private val coroutineScope =
        CoroutineScope(
            Dispatchers.Default + SupervisorJob() + CoroutineName(this::class.simpleName!!),
        )

    override fun onCreate() {
        super.onCreate()

        val koinApplication = koinApplication {
            androidContext(this@FindMyIpApplication)
            modules(coreModule, appModule, capabilitiesModule, featuresModule)
        }
        startKoin(koinApplication)

        context(coroutineScope) { koinApplication.startEventHandlers() }

        coroutineScope.launch {
            val versionName =
                requireNotNull(packageManager.getPackageInfo(packageName, 0).versionName) {
                    "The application package has no version name"
                }
            koinApplication.recordAppLaunch(versionName)
        }
    }
}
