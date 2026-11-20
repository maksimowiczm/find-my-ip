package com.maksimowiczm.findmyip.app.capabilities.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun FindMyIpTheme(content: @Composable (() -> Unit)) {
    val context = LocalContext.current
    val darkTheme = isSystemInDarkTheme()

    val colorScheme =
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            darkTheme -> darkColorScheme()
            else -> lightColorScheme()
        }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
