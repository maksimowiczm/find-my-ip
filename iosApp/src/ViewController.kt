package com.maksimowiczm.findmyip.app

import androidx.compose.ui.window.ComposeUIViewController
import com.maksimowiczm.core.compose.utility.DateFormatterImpl
import com.maksimowiczm.core.event.koin.startEventHandlers
import com.maksimowiczm.findmyip.app.koin.appModule
import com.maksimowiczm.findmyip.app.koin.recordAppLaunch
import com.maksimowiczm.findmyip.capabilities.capabilitiesModule
import com.maksimowiczm.findmyip.capabilities.config.FindMyIpConfig
import com.maksimowiczm.findmyip.core.coreModule
import com.maksimowiczm.findmyip.features.featuresModule
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.context.startKoin
import platform.Foundation.NSBundle
import platform.UIKit.UIViewController

private val coroutineScope by
    lazy(LazyThreadSafetyMode.NONE) {
        CoroutineScope(Dispatchers.Default + SupervisorJob() + CoroutineName("IosApp"))
    }

fun startDependencyInjection() {
    val koin = startKoin { modules(coreModule, appModule, capabilitiesModule, featuresModule) }
    context(coroutineScope) { koin.startEventHandlers() }

    coroutineScope.launch {
        val versionName =
            NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String
                ?: error("The application bundle has no short version string")
        koin.recordAppLaunch(versionName)
    }
}

fun ViewController(): UIViewController {
    val config = FindMyIpConfig()

    return ComposeUIViewController {
        FindMyIpApp(config = config, dateFormatter = DateFormatterImpl)
    }
}
