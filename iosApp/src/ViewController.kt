package com.maksimowiczm.findmyip.app

import androidx.compose.ui.window.ComposeUIViewController
import com.maksimowiczm.findmyip.app.di.initKoinApplication
import com.maksimowiczm.findmyip.app.ui.FindMyIpApp
import com.maksimowiczm.findmyip.app.ui.shared.utility.DateFormatterImpl
import org.koin.core.context.startKoin
import platform.UIKit.UIViewController

fun startDependencyInjection() {
    startKoin(initKoinApplication())
}

fun ViewController(): UIViewController {
    val config = FindMyIpConfig()

    return ComposeUIViewController {
        FindMyIpApp(config = config, dateFormatter = DateFormatterImpl)
    }
}
