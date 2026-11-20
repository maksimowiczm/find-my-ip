package com.maksimowiczm.findmyip.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.maksimowiczm.findmyip.app.ui.FindMyIpApp

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Find my IP") {
        FindMyIpApp()
    }
}
