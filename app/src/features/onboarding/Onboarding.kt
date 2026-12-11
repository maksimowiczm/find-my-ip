package com.maksimowiczm.findmyip.features.onboarding

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@Composable
fun Onboarding(
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LandingScreen(
        onContinue = onCompleted,
        modifier = modifier,
    )
}
