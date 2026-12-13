package com.maksimowiczm.findmyip.app

import android.app.Application
import android.content.Intent
import android.os.Build
import com.maksimowiczm.core.event.koin.startEventHandlers
import com.maksimowiczm.findmyip.R
import com.maksimowiczm.findmyip.app.koin.appModule
import com.maksimowiczm.findmyip.app.koin.recordAppLaunch
import com.maksimowiczm.findmyip.capabilities.capabilitiesModule
import com.maksimowiczm.findmyip.core.coreModule
import com.maksimowiczm.findmyip.core.notifications.infrastructure.AndroidChannelIdProvider
import com.maksimowiczm.findmyip.core.notifications.infrastructure.AndroidNotificationIconProvider
import com.maksimowiczm.findmyip.features.featuresModule
import com.maksimowiczm.findmyip.features.monitoring.infrastructure.MonitoringNotificationDefaultsProvider
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.plugin.module.dsl.factory

class FindMyIpApplication : Application() {
    val coroutineScope =
        CoroutineScope(Dispatchers.Default + SupervisorJob() + CoroutineName("FindMyIpApplication"))

    val versionName
        get() = packageManager.getPackageInfo(packageName, 0).versionName

    override fun onCreate() {
        super.onCreate()

        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            handleUncaughtException(e)
        }

        val koinApplication = koinApplication {
            androidContext(this@FindMyIpApplication)
            workManagerFactory()
            modules(
                coreModule,
                appModule,
                capabilitiesModule,
                featuresModule,
                module {
                    factory<NotificationDefaultsProvider>()
                        .binds(
                            arrayOf(
                                AndroidNotificationIconProvider::class,
                                AndroidChannelIdProvider::class,
                            ),
                        )
                    factory<MonitoringNotificationDefaults>()
                        .bind<MonitoringNotificationDefaultsProvider>()
                },
            )
        }
        startKoin(koinApplication)

        context(coroutineScope) { koinApplication.startEventHandlers() }

        coroutineScope.launch {
            koinApplication.recordAppLaunch(
                requireNotNull(versionName) {
                    "The application package has no version name"
                },
            )
        }
    }

    private fun handleUncaughtException(e: Throwable) {
        val report = buildString {
            appendLine("${getString(R.string.app_name)} $versionName")
            appendLine("Android ${Build.VERSION.RELEASE} (${Build.VERSION.SDK_INT})")
            appendLine("${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine()
            appendLine(e.stackTraceToString())
        }

        val intent =
            Intent(this, CrashReportActivity::class.java).apply {
                putExtra(
                    CrashReportActivity.EXTRA_CRASH_MESSAGE,
                    report,
                )
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP,
                )
            }

        startActivity(intent)
    }
}
