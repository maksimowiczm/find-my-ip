package com.maksimowiczm.findmyip.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maksimowiczm.core.compose.utility.DateFormatter
import com.maksimowiczm.core.compose.utility.LocalDateFormatter
import com.maksimowiczm.findmyip.app.navigation.FindMyIpNavDisplay
import com.maksimowiczm.findmyip.capabilities.config.FindMyIpConfig
import com.maksimowiczm.findmyip.capabilities.config.LocalFindMyIpConfig
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.features.onboarding.Onboarding
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import org.koin.compose.viewmodel.koinViewModel

@Composable
@DevelopmentEntryPoint
fun FindMyIpApp(
    config: FindMyIpConfig,
    dateFormatter: DateFormatter,
) {
    val viewModel: AppViewModel = koinViewModel()
    val status by viewModel.status.collectAsStateWithLifecycle()

    CompositionLocalProvider(
        LocalFindMyIpConfig provides config,
        LocalDateFormatter provides dateFormatter,
    ) {
        FindMyIpTheme {
            when (status) {
                AppStatus.Splash ->
                    Box(
                        Modifier.background(MaterialTheme.colorScheme.surface).fillMaxSize(),
                    )
                AppStatus.Onboarding ->
                    Onboarding(
                        onCompleted = viewModel::completeOnboarding,
                    )
                AppStatus.Main -> FindMyIpNavDisplay()
            }
        }
    }
}
