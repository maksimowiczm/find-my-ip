package com.maksimowiczm.findmyip.app

import androidx.compose.runtime.*
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.maksimowiczm.findmyip.app.ui.FindMyIpApp
import com.maksimowiczm.findmyip.app.ui.shared.utility.DateFormatterImpl
import com.maksimowiczm.findmyip.app.ui.shared.utility.LocalDateFormatter

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Find my IP") {
        CompositionLocalProvider(LocalDateFormatter provides DateFormatterImpl) { FindMyIpApp() }
    }
}
