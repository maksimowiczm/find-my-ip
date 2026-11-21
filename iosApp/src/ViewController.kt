package com.maksimowiczm.findmyip.app

import androidx.compose.runtime.*
import androidx.compose.ui.window.ComposeUIViewController
import com.maksimowiczm.findmyip.app.ui.FindMyIpApp
import com.maksimowiczm.findmyip.app.ui.shared.utility.DateFormatterImpl
import com.maksimowiczm.findmyip.app.ui.shared.utility.LocalDateFormatter

fun ViewController() = ComposeUIViewController {
    CompositionLocalProvider(LocalDateFormatter provides DateFormatterImpl) { FindMyIpApp() }
}
