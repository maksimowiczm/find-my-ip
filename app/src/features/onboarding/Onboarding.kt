package com.maksimowiczm.findmyip.features.onboarding

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maksimowiczm.core.compose.extensions.collectEffectWithLifecycle
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.databasesDir
import io.github.vinceglb.filekit.div
import io.github.vinceglb.filekit.exists
import io.github.vinceglb.filekit.path
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun Onboarding(
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: OnboardingViewModel = koinViewModel()
    viewModel.uiEvents.collectEffectWithLifecycle {
        onCompleted()
    }
    val progress by viewModel.progress.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        val restoreCandidate = FileKit.databasesDir / "database"
        if (restoreCandidate.exists()) {
            viewModel.discoverDatabase(restoreCandidate.path)
        }
    }

    LandingScreen(
        onContinue = viewModel::completeOnboarding,
        progress = progress.takeIf { it > 0 }?.let { { it } },
        modifier = modifier,
    )
}
