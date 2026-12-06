package com.maksimowiczm.findmyip.app

import androidx.compose.runtime.*
import com.maksimowiczm.core.compose.utility.DateFormatter
import com.maksimowiczm.core.compose.utility.LocalDateFormatter
import com.maksimowiczm.findmyip.app.navigation.FindMyIpNavDisplay
import com.maksimowiczm.findmyip.capabilities.config.FindMyIpConfig
import com.maksimowiczm.findmyip.capabilities.config.LocalFindMyIpConfig
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import org.jetbrains.compose.reload.DevelopmentEntryPoint

@Composable
@DevelopmentEntryPoint
fun FindMyIpApp(
    config: FindMyIpConfig,
    dateFormatter: DateFormatter,
) {
    CompositionLocalProvider(
        LocalFindMyIpConfig provides config,
        LocalDateFormatter provides dateFormatter,
    ) {
        FindMyIpTheme {
            FindMyIpNavDisplay()
        }
    }
}
