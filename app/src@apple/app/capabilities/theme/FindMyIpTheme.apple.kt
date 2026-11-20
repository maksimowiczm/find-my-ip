package com.maksimowiczm.findmyip.app.capabilities.theme

import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.*

@Composable
actual fun FindMyIpTheme(
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(content = content)
}
