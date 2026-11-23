package com.maksimowiczm.findmyip.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.maksimowiczm.findmyip.app.ui.FindMyIpApp
import com.maksimowiczm.findmyip.app.ui.shared.utility.DateFormatterImpl

fun main() {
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
