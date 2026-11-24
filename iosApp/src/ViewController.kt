package com.maksimowiczm.findmyip.app

import androidx.compose.ui.window.ComposeUIViewController
import com.maksimowiczm.core.compose.utility.DateFormatterImpl
import com.maksimowiczm.core.event.di.startEventHandlers
import com.maksimowiczm.findmyip.app.koin.initKoinApplication
import com.maksimowiczm.findmyip.capabilities.config.FindMyIpConfig
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.context.startKoin
import platform.UIKit.UIViewController

private val coroutineScope by
    lazy(LazyThreadSafetyMode.NONE) {
        CoroutineScope(Dispatchers.Default + SupervisorJob() + CoroutineName("IosApp"))
    }

fun startDependencyInjection() {
    val koin = initKoinApplication()
    startKoin(koin)
    context(coroutineScope) { koin.startEventHandlers() }
}

fun ViewController(): UIViewController {
    val config = FindMyIpConfig()

    return ComposeUIViewController {
        FindMyIpApp(config = config, dateFormatter = DateFormatterImpl)
    }
}
