package com.maksimowiczm.findmyip.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.maksimowiczm.core.compose.utility.DateFormatterImpl
import com.maksimowiczm.core.event.koin.startEventHandlers
import com.maksimowiczm.findmyip.app.koin.appModule
import com.maksimowiczm.findmyip.app.koin.recordAppLaunch
import com.maksimowiczm.findmyip.capabilities.capabilitiesModule
import com.maksimowiczm.findmyip.capabilities.config.FindMyIpConfig
import com.maksimowiczm.findmyip.core.coreModule
import com.maksimowiczm.findmyip.features.featuresModule
import io.github.vinceglb.filekit.FileKit
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.context.startKoin

fun main() {
    FileKit.init("Find my IP")

    val coroutineScope =
        CoroutineScope(Dispatchers.Default + SupervisorJob() + CoroutineName("DesktopApp"))

    val koin = startKoin { modules(coreModule, appModule, capabilitiesModule, featuresModule) }

    context(coroutineScope) { koin.startEventHandlers() }
    coroutineScope.launch { koin.recordAppLaunch(BuildConfig.VERSION_NAME) }

    val config = FindMyIpConfig()

    application {
        Window(onCloseRequest = ::exitApplication, title = "Find my IP") {
            FindMyIpApp(
                config = config,
                dateFormatter = DateFormatterImpl,
            )
        }
    }
}
