package com.maksimowiczm.findmyip.features.onboarding

import androidx.compose.ui.util.lerp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksimowiczm.findmyip.core.provider.application.ProviderService
import com.maksimowiczm.findmyip.core.provider.domain.PredefinedProviders
import com.maksimowiczm.findmyip.core.provider.domain.PredefinedProviders.toSeedCommand
import com.maksimowiczm.findmyip.features.onboarding.dataimport.findmyip4.ImportFindMyIp4UseCase
import com.maksimowiczm.findmyip.features.onboarding.dataimport.findmyip4.verifyFindMyIp4Hash
import com.maksimowiczm.findmyip.features.onboarding.dataimport.findmyip5.ImportFindMyIp5UseCase
import com.maksimowiczm.findmyip.features.onboarding.dataimport.findmyip5.verifyFindMyIp5Hash
import io.github.vinceglb.filekit.PlatformFile
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class OnboardingViewModel(
    private val providerService: ProviderService,
    private val import4: ImportFindMyIp4UseCase,
    private val import5: ImportFindMyIp5UseCase,
) : ViewModel() {
    private val _uiEvents = Channel<OnboardingCompletedUiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()

    val progress: StateFlow<Float>
        field = MutableStateFlow(0f)

    private var database: OnboardingDatabase? = null

    fun discoverDatabase(path: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                try {
                    PlatformFile(path).verifyFindMyIp4Hash()
                    database = OnboardingDatabase.FindMyIp4(path)
                    return@withContext
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {}

                try {
                    PlatformFile(path).verifyFindMyIp5Hash()
                    database = OnboardingDatabase.FindMyIp5(path)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {}
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            val start = TimeSource.Monotonic.markNow()

            when (val database = database) {
                is OnboardingDatabase.FindMyIp4 ->
                    import4.import(database.path).collectLatest {
                        progress.value = lerp(0f, .75f, it)
                    }
                is OnboardingDatabase.FindMyIp5 ->
                    import5.import(database.path).collectLatest {
                        progress.value = lerp(0f, .75f, it)
                    }
                null ->
                    arrayOf(
                            PredefinedProviders.ipifyV4,
                            PredefinedProviders.ipifyV6,
                        )
                        .map { it.toSeedCommand() }
                        .forEach { provider ->
                            providerService.handle(provider.id, provider)
                        }
            }

            val from = progress.value
            val duration = maxOf(150.milliseconds, 500.milliseconds - start.elapsedNow())
            val finishStart = TimeSource.Monotonic.markNow()
            do {
                val t = (finishStart.elapsedNow() / duration).toFloat().coerceAtMost(1f)
                progress.value = lerp(from, 1f, t)
                delay(16.milliseconds)
            } while (t < 1f)

            _uiEvents.send(OnboardingCompletedUiEvent)
        }
    }
}
