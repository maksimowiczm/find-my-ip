package com.maksimowiczm.findmyip.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.maksimowiczm.core.compose.utility.DateFormatterImpl
import com.maksimowiczm.core.event.di.startEventHandlers
import com.maksimowiczm.findmyip.app.koin.initKoinApplication
import com.maksimowiczm.findmyip.capabilities.config.FindMyIpConfig
import io.github.vinceglb.filekit.FileKit
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.context.startKoin

fun main() {
    FileKit.init("Find my IP")

    val coroutineScope =
        CoroutineScope(Dispatchers.Default + SupervisorJob() + CoroutineName("DesktopApp"))

    val koin = initKoinApplication()
    startKoin(koin)
    context(coroutineScope) { koin.startEventHandlers() }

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
